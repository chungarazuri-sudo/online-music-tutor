package com.proyecto.backend.exception;

import java.io.Serial;

/**
 * Se lanza cuando un recurso solicitado (Curso, Tutor, Sesion, Instrumento) no existe.
 * El GlobalExceptionHandler la traduce a un HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
