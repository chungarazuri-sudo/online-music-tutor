package com.proyecto.backend.exception;

import java.io.Serial;

/**
 * Se lanza cuando se viola una regla de negocio (ej: codigo duplicado).
 * El GlobalExceptionHandler la traduce a un HTTP 400.
 */
public class BusinessException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public BusinessException(String message) {
        super(message);
    }
}
