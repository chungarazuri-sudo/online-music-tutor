package com.proyecto.backend.service;

import com.proyecto.backend.entity.Tutor;
import com.proyecto.backend.exception.ResourceNotFoundException;
import com.proyecto.backend.repository.TutorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TutorService {

    private final TutorRepository tutorRepository;

    public TutorService(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    public List<Tutor> listarTodos() {
        return tutorRepository.findAll();
    }

    public Tutor buscarPorId(Long id) {
        return tutorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor no encontrado con id: " + id));
    }

    public Tutor crear(Tutor tutor) {
        return tutorRepository.save(tutor);
    }

    public Tutor actualizar(Long id, Tutor datos) {
        Tutor existente = buscarPorId(id);
        existente.setNombre(datos.getNombre());
        existente.setEspecialidad(datos.getEspecialidad());
        existente.setTelefono(datos.getTelefono());
        existente.setEmail(datos.getEmail());
        return tutorRepository.save(existente);
    }

    public void eliminar(Long id) {
        Tutor existente = buscarPorId(id);
        tutorRepository.delete(existente);
    }
}
