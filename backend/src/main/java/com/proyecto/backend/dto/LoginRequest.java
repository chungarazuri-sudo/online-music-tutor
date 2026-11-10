package com.proyecto.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import org.jspecify.annotations.Nullable;

/** Credenciales enviadas a POST /api/auth/login. */
public record LoginRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Schema(example = "admin")
        @Nullable String username,

        @NotBlank(message = "La contrasena es obligatoria")
        @Schema(example = "admin123")
        @Nullable String password) {
}
