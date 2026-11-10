package com.proyecto.backend.dto;

import com.proyecto.backend.enums.Rol;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Respuesta del login. El {@code token} se envia luego en el header
 * {@code Authorization: Bearer <token>}.
 */
public record LoginResponse(
        @Schema(description = "JWT firmado con HS256") String token,
        @Schema(example = "Bearer") String tipo,
        @Schema(example = "admin") String username,
        @Schema(example = "ADMIN") Rol rol,
        @Schema(description = "Fecha de expiracion del token en milisegundos (epoch)") long expiraEn) {

    public LoginResponse(String token, String username, Rol rol, long expiraEn) {
        this(token, "Bearer", username, rol, expiraEn);
    }
}
