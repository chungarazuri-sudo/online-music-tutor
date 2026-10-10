package com.proyecto.backend.service;

import com.proyecto.backend.entity.Curso;
import com.proyecto.backend.entity.SesionAprendizaje;
import com.proyecto.backend.entity.Instrumento;
import com.proyecto.backend.entity.Tutor;
import com.proyecto.backend.exception.BusinessException;
import com.proyecto.backend.exception.ResourceNotFoundException;
import com.proyecto.backend.repository.CursoRepository;
import com.proyecto.backend.repository.SesionAprendizajeRepository;
import com.proyecto.backend.repository.InstrumentoRepository;
import com.proyecto.backend.repository.TutorRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SesionAprendizajeService {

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
        return sesionRepository.findAll();
    }

    public SesionAprendizaje buscarPorId(Long id) {
        return sesionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sesion de aprendizaje no encontrada con id: " + id));
    }

    public SesionAprendizaje crear(SesionAprendizaje sesion) {
        resolverRelaciones(sesion);
        return sesionRepository.save(sesion);
    }

    public SesionAprendizaje actualizar(Long id, SesionAprendizaje datos) {
        SesionAprendizaje existente = buscarPorId(id);
        resolverRelaciones(datos);

        existente.setDescripcion(datos.getDescripcion());
        existente.setFechaProgramada(datos.getFechaProgramada());
        existente.setFechaRealizada(datos.getFechaRealizada());
        existente.setEstado(datos.getEstado());
        existente.setCurso(datos.getCurso());
        existente.setTutor(datos.getTutor());
        existente.setInstrumentos(datos.getInstrumentos());

        return sesionRepository.save(existente);
    }

    public void eliminar(Long id) {
        SesionAprendizaje existente = buscarPorId(id);
        sesionRepository.delete(existente);
    }

    /**
     * Verifica que el curso, el tutor y los instrumentos referenciados por id
     * realmente existan en la base de datos antes de guardar la sesion.
     * Si alguna referencia llega sin id responde 400 (BusinessException).
     */
    private void resolverRelaciones(SesionAprendizaje sesion) {
        if (sesion.getCurso() != null) {
            if (sesion.getCurso().getId() == null) {
                throw new BusinessException("El curso debe indicar su id");
            }
            Curso curso = cursoRepository.findById(sesion.getCurso().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Curso no encontrado con id: " + sesion.getCurso().getId()));
            sesion.setCurso(curso);
        }

        if (sesion.getTutor() != null) {
            if (sesion.getTutor().getId() == null) {
                throw new BusinessException("El tutor debe indicar su id");
            }
            Tutor tutor = tutorRepository.findById(sesion.getTutor().getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Tutor no encontrado con id: " + sesion.getTutor().getId()));
            sesion.setTutor(tutor);
        }

        if (sesion.getInstrumentos() != null && !sesion.getInstrumentos().isEmpty()) {
            List<Instrumento> instrumentosCompletos = new ArrayList<>();
            for (Instrumento r : sesion.getInstrumentos()) {
                if (r == null || r.getId() == null) {
                    throw new BusinessException("Cada instrumento debe indicar su id");
                }
                Instrumento instrumento = instrumentoRepository.findById(r.getId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Instrumento no encontrado con id: " + r.getId()));
                instrumentosCompletos.add(instrumento);
            }
            sesion.setInstrumentos(instrumentosCompletos);
        }
    }
}
