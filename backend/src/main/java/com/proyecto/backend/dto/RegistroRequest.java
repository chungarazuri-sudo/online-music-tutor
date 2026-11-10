package com.proyecto.backend.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

/** Datos para POST /api/auth/registro. Todo usuario registrado obtiene el rol USER. */
public record RegistroRequest(
        @NotBlank(message = "El nombre de usuario es obligatorio")
        @Pattern(regexp = "^[A-Za-z0-9._-]{3,30}$",
                message = "El usuario debe tener de 3 a 30 caracteres: letras, numeros, punto, guion o guion bajo")
        @Schema(example = "maria")
        @Nullable String username,

        @NotBlank(message = "La contrasena es obligatoria")
        @Size(min = 6, max = 72, message = "La contrasena debe tener entre 6 y 72 caracteres")
        @Schema(example = "maria123")
        @Nullable String password,

        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El formato del correo no es valido")
        @Schema(example = "maria@strinming.com")
        @Nullable String email) {
}
