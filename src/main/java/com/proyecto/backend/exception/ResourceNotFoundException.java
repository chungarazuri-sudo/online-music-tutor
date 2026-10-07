package com.proyecto.backend.exception;

/**
 * Se lanza cuando un recurso solicitado (Curso, Tutor, Sesion, Instrumento) no existe.
 * El GlobalExceptionHandler la traduce a un HTTP 404.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
