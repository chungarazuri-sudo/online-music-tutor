package com.proyecto.backend.exception;

import com.proyecto.backend.util.Nulos;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Estructura estandar de respuesta de error para toda la API.
 *
 * @param timestamp momento del error
 * @param status    codigo HTTP
 * @param error     nombre corto del error (ej. "Unauthorized")
 * @param message   mensaje legible para el usuario
 * @param path      ruta solicitada
 * @param details   detalle por campo en errores de validacion (lista vacia si no aplica)
 */
public record ErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        List<String> details) {

    public ErrorResponse(int status, String error, String message, String path) {
        this(status, error, message, path, new ArrayList<>());
    }

    public ErrorResponse(int status, String error, String message, String path, List<String> details) {
        this(Nulos.noNulo(LocalDateTime.now()), status, error, message, path, details);
    }

    /** JSON escrito a mano para los filtros de seguridad, que corren antes de Spring MVC. */
    public String toJson() {
        StringBuilder sb = new StringBuilder("{");
        sb.append("\"timestamp\":\"").append(timestamp).append("\",");
        sb.append("\"status\":").append(status).append(',');
        sb.append("\"error\":\"").append(escapar(error)).append("\",");
        sb.append("\"message\":\"").append(escapar(message)).append("\",");
        sb.append("\"path\":\"").append(escapar(path)).append("\",");
        sb.append("\"details\":[");
        String separador = "";
        for (String detalle : details) {
            sb.append(separador).append('"').append(escapar(Nulos.texto(detalle))).append('"');
            separador = ",";
        }
        sb.append("]}");
        return Nulos.noNulo(sb.toString());
    }

    private static String escapar(String texto) {
        StringBuilder sb = new StringBuilder();
        for (char c : texto.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                default -> sb.append(c);
            }
        }
        return Nulos.noNulo(sb.toString());
    }
}
