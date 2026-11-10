package com.proyecto.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.proyecto.backend.enums.EstadoSesion;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "sesiones_aprendizaje")
public class SesionAprendizaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private @Nullable Long id;

    @NotBlank(message = "La descripcion es obligatoria")
    @Size(min = 10, max = 500, message = "La descripcion debe tener entre 10 y 500 caracteres")
    @Column(length = 500)
    @Schema(example = "Clase inicial de guitarra acustica")
    private @Nullable String descripcion;

    @NotNull(message = "La fecha programada es obligatoria")
    @Schema(example = "2026-12-01")
    private @Nullable LocalDate fechaProgramada;

    @Schema(description = "Obligatoria solo si el estado es COMPLETADA", example = "2026-12-01")
    private @Nullable LocalDate fechaRealizada;

    @NotNull(message = "El estado de la sesion es obligatorio")
    @Enumerated(EnumType.STRING)
    private @Nullable EstadoSesion estado;

    @NotNull(message = "Debe indicar el curso asociado")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "curso_id", nullable = false)
    @Schema(description = "Basta con enviar el id del curso")
    private @Nullable Curso curso;

    @NotNull(message = "Debe indicar el tutor asignado")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tutor_id", nullable = false)
    @Schema(description = "Basta con enviar el id del tutor")
    private @Nullable Tutor tutor;

    @ManyToMany
    @JoinTable(
            name = "sesion_instrumento",
            joinColumns = @JoinColumn(name = "sesion_id"),
            inverseJoinColumns = @JoinColumn(name = "instrumento_id")
    )
    @Schema(description = "Basta con enviar el id de cada instrumento")
    private List<Instrumento> instrumentos = new ArrayList<>();

    public SesionAprendizaje() {
    }

    public @Nullable Long getId() {
        return id;
    }

    public void setId(@Nullable Long id) {
        this.id = id;
    }

    public @Nullable String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(@Nullable String descripcion) {
        this.descripcion = descripcion;
    }

    public @Nullable LocalDate getFechaProgramada() {
        return fechaProgramada;
    }

    public void setFechaProgramada(@Nullable LocalDate fechaProgramada) {
        this.fechaProgramada = fechaProgramada;
    }

    public @Nullable LocalDate getFechaRealizada() {
        return fechaRealizada;
    }

    public void setFechaRealizada(@Nullable LocalDate fechaRealizada) {
        this.fechaRealizada = fechaRealizada;
    }

    public @Nullable EstadoSesion getEstado() {
        return estado;
    }

    public void setEstado(@Nullable EstadoSesion estado) {
        this.estado = estado;
    }

    public @Nullable Curso getCurso() {
        return curso;
    }

    public void setCurso(@Nullable Curso curso) {
        this.curso = curso;
    }

    public @Nullable Tutor getTutor() {
        return tutor;
    }

    public void setTutor(@Nullable Tutor tutor) {
        this.tutor = tutor;
    }

    /** Nunca nulo: si el JSON trae "instrumentos": null se guarda una lista vacia. */
    public List<Instrumento> getInstrumentos() {
        return instrumentos;
    }

    public void setInstrumentos(@Nullable List<Instrumento> instrumentos) {
        this.instrumentos = instrumentos != null ? new ArrayList<>(instrumentos) : new ArrayList<>();
    }
}
