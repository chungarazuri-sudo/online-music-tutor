package com.proyecto.backend.repository;

import com.proyecto.backend.entity.Curso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoRepository extends JpaRepository<Curso, Long> {
    boolean existsByCodigoCurso(String codigoCurso);
}
