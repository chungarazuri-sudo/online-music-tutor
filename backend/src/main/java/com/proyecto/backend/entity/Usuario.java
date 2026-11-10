package com.proyecto.backend.entity;

import com.proyecto.backend.enums.Rol;
import jakarta.persistence.*;
import org.jspecify.annotations.Nullable;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private @Nullable Long id;

    @Column(unique = true, nullable = false, length = 30)
    private String username = "";

    /** Hash BCrypt de la contrasena (nunca se guarda en texto plano). */
    @Column(nullable = false)
    private String password = "";

    @Column(unique = true, nullable = false)
    private String email = "";

    /**
     * Rol del usuario. Puede ser nulo en usuarios creados antes de la T3;
     * en ese caso se les trata como {@link Rol#USER}.
     */
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private @Nullable Rol rol;

    public Usuario() {
    }

    public Usuario(String username, String password, String email, Rol rol) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.rol = rol;
    }

    public @Nullable Long getId() {
        return id;
    }

    public void setId(@Nullable Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /** Rol efectivo: los usuarios antiguos sin rol se consideran USER. */
    public Rol getRol() {
        Rol actual = rol;
        return actual != null ? actual : Rol.USER;
    }

    public void setRol(Rol rol) {
        this.rol = rol;
    }
}
