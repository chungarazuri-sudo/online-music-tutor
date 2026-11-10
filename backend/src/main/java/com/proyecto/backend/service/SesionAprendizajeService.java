package com.proyecto.backend.service;

import com.proyecto.backend.dto.PageResponse;
import com.proyecto.backend.entity.Curso;
import com.proyecto.backend.entity.Instrumento;
import com.proyecto.backend.entity.SesionAprendizaje;
import com.proyecto.backend.entity.Tutor;
import com.proyecto.backend.enums.EstadoCurso;
import com.proyecto.backend.enums.EstadoSesion;
import com.proyecto.backend.exception.BusinessException;
import com.proyecto.backend.exception.ResourceNotFoundException;
import com.proyecto.backend.repository.CursoRepository;
import com.proyecto.backend.repository.InstrumentoRepository;
import com.proyecto.backend.repository.SesionAprendizajeRepository;
import com.proyecto.backend.repository.TutorRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
@Transactional(readOnly = true)
public class SesionAprendizajeService {

    private static final String[] CAMPOS_ORDEN = {"id", "fechaProgramada", "fechaRealizada", "estado", "descripcion"};

    private final SesionAprendizajeRepository sesionRepository;
    private final CursoRepository cursoRepository;
    private final TutorRepository tutorRepository;
    private final InstrumentoRepository instrumentoRepository;

    public SesionAprendizajeService(SesionAprendizajeRepository sesionRepository,
                                    CursoRepository cursoRepository,
                                    TutorRepository tutorRepository,
                                    InstrumentoRepository instrumentoRepository) {
        this.sesionRepository = sesionRepository;
        this.cursoRepository = cursoRepository;
        this.tutorRepository = tutorRepository;
        this.instrumentoRepository = instrumentoRepository;
    }

    public List<SesionAprendizaje> listarTodas() {
        return sesionRepository.findAll(Sort.by("fechaProgramada"));
    }

    public PageResponse<SesionAprendizaje> paginar(@Nullable String buscar, @Nullable EstadoSesion estado, Pageable pageable) {
        Pageable valido = Paginacion.validarOrden(pageable, CAMPOS_ORDEN);
        return PageResponse.de(sesionRepository.buscar(Paginacion.patronBusqueda(buscar), estado, valido));
    }

    public SesionAprendizaje buscarPorId(Long id) {
        SesionAprendizaje encontrado = sesionRepository.findById(id).orElse(null);
        if (encontrado == null) {
            throw new ResourceNotFoundException("Sesion de aprendizaje no encontrada con id: " + id);
        }
        return encontrado;
    }

    @Transactional
    public SesionAprendizaje crear(SesionAprendizaje sesion) {
        Curso curso = resolverCurso(sesion.getCurso());
        if (curso.getEstado() == EstadoCurso.INACTIVO) {
            throw new BusinessException("No se pueden programar sesiones en un curso INACTIVO");
        }
        sesion.setCurso(curso);
        sesion.setTutor(resolverTutor(sesion.getTutor()));
        sesion.setInstrumentos(resolverInstrumentos(sesion.getInstrumentos()));
        sesion.setDescripcion(Paginacion.recortar(sesion.getDescripcion()));
        validarFechas(sesion);
        sesion.setId(null); // el id lo genera la base de datos
        return sesionRepository.save(sesion);
    }

    @Transactional
    public SesionAprendizaje actualizar(Long id, SesionAprendizaje datos) {
        SesionAprendizaje existente = buscarPorId(id);

        Curso curso = resolverCurso(datos.getCurso());
        Curso cursoActual = existente.getCurso();
        boolean cambiaDeCurso = cursoActual == null || !Objects.equals(cursoActual.getId(), curso.getId());
        if (cambiaDeCurso && curso.getEstado() == EstadoCurso.INACTIVO) {
            throw new BusinessException("No se puede mover la sesion a un curso INACTIVO");
        }

        existente.setDescripcion(Paginacion.recortar(datos.getDescripcion()));
        existente.setFechaProgramada(datos.getFechaProgramada());
        existente.setFechaRealizada(datos.getFechaRealizada());
        existente.setEstado(datos.getEstado());
        existente.setCurso(curso);
        existente.setTutor(resolverTutor(datos.getTutor()));
        existente.setInstrumentos(resolverInstrumentos(datos.getInstrumentos()));
        validarFechas(existente);

        return sesionRepository.save(existente);
    }

    @Transactional
    public void eliminar(Long id) {
        sesionRepository.delete(buscarPorId(id));
    }

    /**
     * Reglas de fechas:
     * - Una sesion COMPLETADA debe indicar su fecha realizada.
     * - La fecha realizada no puede ser anterior a la programada ni futura.
     */
    private static void validarFechas(SesionAprendizaje sesion) {
        LocalDate programada = sesion.getFechaProgramada();
        LocalDate realizada = sesion.getFechaRealizada();

        if (sesion.getEstado() == EstadoSesion.COMPLETADA && realizada == null) {
            throw new BusinessException("Una sesion COMPLETADA debe indicar la fecha en que se realizo");
        }
        if (realizada != null) {
            if (programada != null && realizada.isBefore(programada)) {
                throw new BusinessException("La fecha realizada no puede ser anterior a la fecha programada");
            }
            if (realizada.isAfter(LocalDate.now())) {
                throw new BusinessException("La fecha realizada no puede ser futura");
            }
        }
    }

    private Curso resolverCurso(@Nullable Curso referencia) {
        Long cursoId = referencia == null ? null : referencia.getId();
        if (cursoId == null) {
            throw new BusinessException("Debe indicar el id del curso");
        }
        Curso curso = cursoRepository.findById(cursoId).orElse(null);
        if (curso == null) {
            throw new ResourceNotFoundException("Curso no encontrado con id: " + cursoId);
        }
        return curso;
    }

    private Tutor resolverTutor(@Nullable Tutor referencia) {
        Long tutorId = referencia == null ? null : referencia.getId();
        if (tutorId == null) {
            throw new BusinessException("Debe indicar el id del tutor");
        }
        Tutor tutor = tutorRepository.findById(tutorId).orElse(null);
        if (tutor == null) {
            throw new ResourceNotFoundException("Tutor no encontrado con id: " + tutorId);
        }
        return tutor;
    }

    /** Verifica que cada instrumento exista y descarta los repetidos. */
    private List<Instrumento> resolverInstrumentos(List<? extends @Nullable Instrumento> referencias) {
        List<Instrumento> instrumentos = new ArrayList<>();
        for (Instrumento referencia : referencias) {
            Long instrumentoId = referencia == null ? null : referencia.getId();
            if (instrumentoId == null) {
                throw new BusinessException("Cada instrumento debe indicar su id");
            }
            if (contieneId(instrumentos, instrumentoId)) {
                continue;
            }
            Instrumento instrumento = instrumentoRepository.findById(instrumentoId).orElse(null);
            if (instrumento == null) {
                throw new ResourceNotFoundException("Instrumento no encontrado con id: " + instrumentoId);
            }
            instrumentos.add(instrumento);
        }
        return instrumentos;
    }

    private static boolean contieneId(List<Instrumento> instrumentos, Long id) {
        for (Instrumento instrumento : instrumentos) {
            if (id.equals(instrumento.getId())) {
                return true;
            }
        }
        return false;
    }
}
