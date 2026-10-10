package com.proyecto.backend.exception;

/**
 * Se lanza cuando se viola una regla de negocio (ej: codigo duplicado).
 * El GlobalExceptionHandler la traduce a un HTTP 400.
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
