package com.proyecto.backend.service;

import com.proyecto.backend.entity.Curso;
import com.proyecto.backend.exception.BusinessException;
import com.proyecto.backend.exception.ResourceNotFoundException;
import com.proyecto.backend.repository.CursoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;

    public CursoService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    public List<Curso> listarTodas() {
        return cursoRepository.findAll();
    }

    public Curso buscarPorId(Long id) {
        return cursoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Curso no encontrado con id: " + id));
    }

    public Curso crear(Curso curso) {
        if (cursoRepository.existsByCodigoCurso(curso.getCodigoCurso())) {
            throw new BusinessException("Ya existe un curso con el codigo: " + curso.getCodigoCurso());
        }
        return cursoRepository.save(curso);
    }

    public Curso actualizar(Long id, Curso datos) {
        Curso existente = buscarPorId(id);
        existente.setNombre(datos.getNombre());
        existente.setDescripcionCorto(datos.getDescripcionCorto());
        existente.setCodigoCurso(datos.getCodigoCurso());
        existente.setFechaCreacion(datos.getFechaCreacion());
        existente.setEstado(datos.getEstado());
        return cursoRepository.save(existente);
    }

    public void eliminar(Long id) {
        Curso existente = buscarPorId(id);
        cursoRepository.delete(existente);
    }
}
