package com.proyecto.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.proyecto.backend.enums.EstadoCurso;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

// Evita el error 500 al serializar a JSON los proxies LAZY de Hibernate
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "cursos")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private @Nullable Long id;

    @NotBlank(message = "El nombre del curso es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Column(nullable = false)
    @Schema(example = "Guitarra para principiantes")
    private @Nullable String nombre;

    @NotBlank(message = "La descripcion corta es obligatoria")
    @Size(max = 255, message = "La descripcion corta no puede superar los 255 caracteres")
    @Schema(example = "Acordes basicos y ritmo")
    private @Nullable String descripcionCorto;

    @NotBlank(message = "El codigo es obligatorio")
    @Size(max = 30, message = "El codigo no puede superar los 30 caracteres")
    @Column(unique = true, nullable = false)
    @Schema(example = "GUI-101")
    private @Nullable String codigoCurso;

    @NotNull(message = "La fecha de creacion es obligatoria")
    @PastOrPresent(message = "La fecha de creacion no puede ser futura")
    @Schema(example = "2026-01-15")
    private @Nullable LocalDate fechaCreacion;

    @NotNull(message = "El estado del curso es obligatorio")
    @Enumerated(EnumType.STRING)
    private @Nullable EstadoCurso estado;

    @JsonIgnore
    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SesionAprendizaje> sesiones = new ArrayList<>();

    public Curso() {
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

    public @Nullable String getDescripcionCorto() {
        return descripcionCorto;
    }

    public void setDescripcionCorto(@Nullable String descripcionCorto) {
        this.descripcionCorto = descripcionCorto;
    }

    public @Nullable String getCodigoCurso() {
        return codigoCurso;
    }

    public void setCodigoCurso(@Nullable String codigoCurso) {
        this.codigoCurso = codigoCurso;
    }

    public @Nullable LocalDate getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(@Nullable LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public @Nullable EstadoCurso getEstado() {
        return estado;
    }

    public void setEstado(@Nullable EstadoCurso estado) {
        this.estado = estado;
    }

    public List<SesionAprendizaje> getSesiones() {
        return sesiones;
    }

    public void setSesiones(List<SesionAprendizaje> sesiones) {
        this.sesiones = sesiones;
    }
}
