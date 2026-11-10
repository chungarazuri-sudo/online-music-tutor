package com.proyecto.backend.service;

import com.proyecto.backend.exception.BusinessException;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Arrays;
import java.util.Locale;

/** Utilidades comunes para los listados paginados y la normalizacion de textos. */
public final class Paginacion {

    private Paginacion() {
    }

    /**
     * Verifica que solo se ordene por campos permitidos; asi un ?sort=campoInexistente
     * responde 400 con un mensaje claro en lugar de un error 500.
     */
    public static Pageable validarOrden(Pageable pageable, String[] camposPermitidos) {
        for (Sort.Order orden : pageable.getSort()) {
            if (!Arrays.asList(camposPermitidos).contains(orden.getProperty())) {
                throw new BusinessException("No se puede ordenar por '" + orden.getProperty()
                        + "'. Campos permitidos: " + String.join(", ", camposPermitidos));
            }
        }
        return pageable;
    }

    /** Convierte el texto de busqueda en un patron LIKE en minusculas, o null si viene vacio. */
    public static @Nullable String patronBusqueda(@Nullable String buscar) {
        String texto = recortar(buscar);
        return texto == null ? null : "%" + texto.toLowerCase(Locale.ROOT) + "%";
    }

    /** Quita espacios al inicio y al final; devuelve null si queda vacio. */
    public static @Nullable String recortar(@Nullable String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim();
        return limpio.isEmpty() ? null : limpio;
    }

    /** Devuelve el valor o lanza 400 si es nulo (despues de @Valid no deberia ocurrir). */
    public static <T> T requerido(@Nullable T valor, String campo) {
        if (valor == null) {
            throw new BusinessException("El campo '" + campo + "' es obligatorio");
        }
        return valor;
    }
}
