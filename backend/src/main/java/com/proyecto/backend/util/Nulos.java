package com.proyecto.backend.util;

import org.jspecify.annotations.Nullable;

/**
 * Puente con librerias que no declaran nulidad (JDK, Servlet, jjwt, SLF4J...).
 * Verifica en tiempo de ejecucion que el valor no sea nulo y lo devuelve como no nulo,
 * asi el analisis de nulos del IDE no muestra advertencias de "unchecked conversion".
 */
public final class Nulos {

    private Nulos() {
    }

    public static <T> T noNulo(@Nullable T valor) {
        if (valor == null) {
            throw new IllegalStateException("Se recibio un valor nulo inesperado");
        }
        return valor;
    }

    /** Devuelve el texto o una cadena vacia si es nulo. */
    public static String texto(@Nullable String valor) {
        if (valor == null) {
            return "";
        }
        return valor;
    }
}
