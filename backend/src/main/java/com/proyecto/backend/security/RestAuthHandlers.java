package com.proyecto.backend.security;

import com.proyecto.backend.exception.ErrorResponse;
import com.proyecto.backend.util.Nulos;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Respuestas JSON de Spring Security, con el mismo formato que el GlobalExceptionHandler:
 * <ul>
 *   <li>401: no hay token, es invalido o expiro.</li>
 *   <li>403: hay token valido pero el rol no tiene permiso (ej. USER intentando eliminar).</li>
 * </ul>
 */
@Component
public class RestAuthHandlers implements AuthenticationEntryPoint, AccessDeniedHandler {

    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response,
                         AuthenticationException authException) throws IOException {
        escribir(response, request, HttpStatus.UNAUTHORIZED,
                "Debes iniciar sesion: el token no fue enviado, es invalido o expiro");
    }

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response,
                       AccessDeniedException accessDeniedException) throws IOException {
        escribir(response, request, HttpStatus.FORBIDDEN,
                "No tienes permisos para realizar esta accion");
    }

    private static void escribir(HttpServletResponse response, HttpServletRequest request,
                                 HttpStatus status, String mensaje) throws IOException {
        ErrorResponse error = new ErrorResponse(status.value(), status.getReasonPhrase(), mensaje,
                Nulos.texto(request.getRequestURI()));
        response.setStatus(status.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(error.toJson());
    }
}
