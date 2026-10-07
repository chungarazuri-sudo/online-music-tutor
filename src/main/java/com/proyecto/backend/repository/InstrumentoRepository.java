package com.proyecto.backend.repository;

import com.proyecto.backend.entity.Instrumento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InstrumentoRepository extends JpaRepository<Instrumento, Long> {
    boolean existsByCodigo(String codigo);
}
