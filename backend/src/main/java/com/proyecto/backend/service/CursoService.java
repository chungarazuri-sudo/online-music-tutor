package com.proyecto.backend.service;

import com.proyecto.backend.dto.PageResponse;
import com.proyecto.backend.entity.Curso;
import com.proyecto.backend.enums.EstadoCurso;
import com.proyecto.backend.exception.BusinessException;
import com.proyecto.backend.exception.ResourceNotFoundException;
import com.proyecto.backend.repository.CursoRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class CursoService {

    /** Campos por los que el frontend puede ordenar el listado paginado. */
    private static final String[] CAMPOS_ORDEN = {"id", "nombre", "codigoCurso", "fechaCreacion", "estado"};

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public List<Curso> listarTodas() {
        return cursoRepository.findAll(Sort.by("nombre"));
    }

    public PageResponse<Curso> paginar(@Nullable String buscar, @Nullable EstadoCurso estado, Pageable pageable) {
        Pageable valido = Paginacion.validarOrden(pageable, CAMPOS_ORDEN);
        return PageResponse.de(cursoRepository.buscar(Paginacion.patronBusqueda(buscar), estado, valido));
    }

    public Curso buscarPorId(Long id) {
        Curso encontrado = cursoRepository.findById(id).orElse(null);
        if (encontrado == null) {
            throw new ResourceNotFoundException("Curso no encontrado con id: " + id);
        }
        return encontrado;
    }

    @Transactional
    public Curso crear(Curso curso) {
        normalizar(curso);
        String codigo = Paginacion.requerido(curso.getCodigoCurso(), "codigoCurso");
        if (cursoRepository.existsByCodigoCursoIgnoreCase(codigo)) {
            throw new BusinessException("Ya existe un curso con el codigo: " + codigo);
        }
        curso.setId(null); // el id lo genera la base de datos
        return cursoRepository.save(curso);
    }

    @Transactional
    public Curso actualizar(Long id, Curso datos) {
        Curso existente = buscarPorId(id);
        normalizar(datos);
        String codigo = Paginacion.requerido(datos.getCodigoCurso(), "codigoCurso");
        if (cursoRepository.existsByCodigoCursoIgnoreCaseAndIdNot(codigo, id)) {
            throw new BusinessException("Ya existe otro curso con el codigo: " + codigo);
        }
        existente.setNombre(datos.getNombre());
        existente.setDescripcionCorto(datos.getDescripcionCorto());
        existente.setCodigoCurso(codigo);
        existente.setFechaCreacion(datos.getFechaCreacion());
        existente.setEstado(datos.getEstado());
        return cursoRepository.save(existente);
    }

    /** Elimina el curso y, en cascada, sus sesiones de aprendizaje. */
    @Transactional
    public void eliminar(Long id) {
        cursoRepository.delete(buscarPorId(id));
    }

    /** Quita espacios sobrantes y guarda el codigo en mayusculas (GUI-101). */
    private static void normalizar(Curso curso) {
        curso.setNombre(Paginacion.recortar(curso.getNombre()));
        curso.setDescripcionCorto(Paginacion.recortar(curso.getDescripcionCorto()));
        String codigo = Paginacion.recortar(curso.getCodigoCurso());
        curso.setCodigoCurso(codigo == null ? null : codigo.toUpperCase(Locale.ROOT));
    }
}
