package com.proyecto.backend.dto;

import com.proyecto.backend.entity.Usuario;
import com.proyecto.backend.enums.Rol;
import org.jspecify.annotations.Nullable;

/** Datos publicos de un usuario (nunca incluye la contrasena). */
public record UsuarioResponse(@Nullable Long id, String username, String email, Rol rol) {

    public static UsuarioResponse de(Usuario usuario) {
        return new UsuarioResponse(usuario.getId(), usuario.getUsername(), usuario.getEmail(), usuario.getRol());
    }
}
