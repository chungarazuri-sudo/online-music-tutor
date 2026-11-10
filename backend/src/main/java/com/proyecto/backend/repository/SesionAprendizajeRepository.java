package com.proyecto.backend.repository;

import com.proyecto.backend.entity.SesionAprendizaje;
import com.proyecto.backend.enums.EstadoSesion;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SesionAprendizajeRepository extends JpaRepository<SesionAprendizaje, Long> {

    /**
     * Busqueda paginada por descripcion, curso o tutor, con filtro opcional por estado.
     * El EntityGraph trae curso y tutor en la misma consulta (evita N+1).
     */
    @EntityGraph(attributePaths = {"curso", "tutor"})
    @Query(value = """
            select s from SesionAprendizaje s
            where (:estado is null or s.estado = :estado)
              and (:texto is null
                   or lower(s.descripcion) like :texto
                   or lower(s.curso.nombre) like :texto
                   or lower(s.curso.codigoCurso) like :texto
                   or lower(s.tutor.nombre) like :texto)
            """,
            countQuery = """
            select count(s) from SesionAprendizaje s
            where (:estado is null or s.estado = :estado)
              and (:texto is null
                   or lower(s.descripcion) like :texto
                   or lower(s.curso.nombre) like :texto
                   or lower(s.curso.codigoCurso) like :texto
                   or lower(s.tutor.nombre) like :texto)
            """)
    Page<SesionAprendizaje> buscar(@Param("texto") @Nullable String texto,
                                   @Param("estado") @Nullable EstadoSesion estado,
                                   Pageable pageable);
}
