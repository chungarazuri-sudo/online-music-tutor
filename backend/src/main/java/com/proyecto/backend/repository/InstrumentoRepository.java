package com.proyecto.backend.repository;

import com.proyecto.backend.entity.Instrumento;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface InstrumentoRepository extends JpaRepository<Instrumento, Long> {

    boolean existsByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCaseAndIdNot(String codigo, Long id);

    /** Busqueda paginada por codigo o nombre. */
    @Query("""
            select i from Instrumento i
            where :texto is null
               or lower(i.codigo) like :texto
               or lower(i.nombre) like :texto
            """)
    Page<Instrumento> buscar(@Param("texto") @Nullable String texto, Pageable pageable);
}
