package com.proyecto.backend.repository;

import com.proyecto.backend.entity.Tutor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TutorRepository extends JpaRepository<Tutor, Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    /** Busqueda paginada por nombre, especialidad, correo o telefono. */
    @Query("""
            select t from Tutor t
            where :texto is null
               or lower(t.nombre) like :texto
               or lower(t.especialidad) like :texto
               or lower(t.email) like :texto
               or t.telefono like :texto
            """)
    Page<Tutor> buscar(@Param("texto") @Nullable String texto, Pageable pageable);
}
