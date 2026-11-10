package com.proyecto.backend.repository;

import com.proyecto.backend.entity.Curso;
import com.proyecto.backend.enums.EstadoCurso;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    boolean existsByCodigoCursoIgnoreCase(String codigoCurso);

    boolean existsByCodigoCursoIgnoreCaseAndIdNot(String codigoCurso, Long id);

    /** Primer curso en el que se pueden programar sesiones (para los ejemplos de Swagger). */
    Optional<Curso> findFirstByEstadoNotOrderByIdDesc(EstadoCurso estado);

    /**
     * Busqueda paginada. {@code texto} ya llega en minusculas y con comodines (%texto%);
     * si es nulo no filtra por texto. Si {@code estado} es nulo no filtra por estado.
     */
    @Query("""
            select c from Curso c
            where (:estado is null or c.estado = :estado)
              and (:texto is null
                   or lower(c.nombre) like :texto
                   or lower(c.codigoCurso) like :texto
                   or lower(c.descripcionCorto) like :texto)
            """)
    Page<Curso> buscar(@Param("texto") @Nullable String texto,
                       @Param("estado") @Nullable EstadoCurso estado,
                       Pageable pageable);
}
