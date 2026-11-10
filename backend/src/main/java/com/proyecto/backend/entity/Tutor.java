package com.proyecto.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

// Evita el error 500 al serializar a JSON los proxies LAZY de Hibernate
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "tutors")
public class Tutor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private @Nullable Long id;

    @NotBlank(message = "El nombre del tutor es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Schema(example = "Juan Perez")
    private @Nullable String nombre;

    @NotBlank(message = "La especialidad es obligatoria")
    @Size(max = 100, message = "La especialidad no puede superar los 100 caracteres")
    @Schema(example = "Guitarra clasica")
    private @Nullable String especialidad;

    @NotBlank(message = "El telefono es obligatorio")
    @Pattern(regexp = "^[0-9]{9}$", message = "El telefono debe tener 9 digitos")
    @Schema(example = "987654321")
    private @Nullable String telefono;

    @Email(message = "El formato del correo no es valido")
    @Schema(example = "juan.perez@strinming.com")
    private @Nullable String email;

    @JsonIgnore
    @OneToMany(mappedBy = "tutor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SesionAprendizaje> sesiones = new ArrayList<>();

    public Tutor() {
    }

    public @Nullable Long getId() {
        return id;
    }

    public void setId(@Nullable Long id) {
        this.id = id;
    }

    public @Nullable String getNombre() {
        return nombre;
    }

    public void setNombre(@Nullable String nombre) {
        this.nombre = nombre;
    }

    public @Nullable String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(@Nullable String especialidad) {
        this.especialidad = especialidad;
    }

    public @Nullable String getTelefono() {
        return telefono;
    }

    public void setTelefono(@Nullable String telefono) {
        this.telefono = telefono;
    }

    public @Nullable String getEmail() {
        return email;
    }

    public void setEmail(@Nullable String email) {
        this.email = email;
    }

    public List<SesionAprendizaje> getSesiones() {
        return sesiones;
    }

    public void setSesiones(List<SesionAprendizaje> sesiones) {
        this.sesiones = sesiones;
    }
}
