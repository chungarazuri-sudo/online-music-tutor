package com.proyecto.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;

import java.util.List;

/**
 * Respuesta paginada estable para el frontend (no expone la estructura interna de Spring Data).
 *
 * @param content       registros de la pagina actual
 * @param page          numero de pagina (empieza en 0)
 * @param size          tamano de pagina solicitado
 * @param totalElements total de registros que cumplen el filtro
 * @param totalPages    total de paginas
 * @param first         true si es la primera pagina
 * @param last          true si es la ultima pagina
 * @param sort          orden aplicado, ej. "nombre,asc"
 */
public record PageResponse<T>(
        List<T> content,
        @Schema(example = "0") int page,
        @Schema(example = "10") int size,
        @Schema(example = "42") long totalElements,
        @Schema(example = "5") int totalPages,
        boolean first,
        boolean last,
        @Schema(example = "nombre,asc") String sort) {

    public static <T> PageResponse<T> de(Page<T> pagina) {
        String orden = "";
        for (Sort.Order o : pagina.getSort()) {
            orden = o.getProperty() + (o.isAscending() ? ",asc" : ",desc");
            break;
        }
        return new PageResponse<>(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast(),
                orden);
    }
}
