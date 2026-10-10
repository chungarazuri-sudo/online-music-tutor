package com.proyecto.backend.repository;

import com.proyecto.backend.entity.SesionAprendizaje;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SesionAprendizajeRepository extends JpaRepository<SesionAprendizaje, Long> {
    List<SesionAprendizaje> findByCursoId(Long cursoId);
    List<SesionAprendizaje> findByTutorId(Long tutorId);
}
