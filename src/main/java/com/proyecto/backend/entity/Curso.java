package com.proyecto.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.proyecto.backend.enums.EstadoCurso;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;
import java.util.List;

// Evita el error 500 al serializar a JSON los proxies LAZY de Hibernate
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "cursos")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre del curso es obligatorio")
    @Column(nullable = false)
    private String nombre;

    @NotBlank(message = "El descripcionCorto es obligatorio")
    private String descripcionCorto;

    @NotBlank(message = "El codigo es obligatorio")
    @Column(unique = true, nullable = false)
    private String codigoCurso;

    @NotNull(message = "La fecha de creacion es obligatoria")
    @PastOrPresent(message = "La fecha de creacion no puede ser futura")
    private LocalDate fechaCreacion;

    @NotNull(message = "El estado del curso es obligatorio")
    @Enumerated(EnumType.STRING)
    private EstadoCurso estado;

    @JsonIgnore
    @OneToMany(mappedBy = "curso", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SesionAprendizaje> sesiones;
    public Curso() {}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcionCorto() {
        return descripcionCorto;
    }
    public void setDescripcionCorto(String descripcionCorto) {
        this.descripcionCorto = descripcionCorto;
    }

    public String getCodigoCurso() {
        return codigoCurso;
    }
    public void setCodigoCurso(String codigoCurso) {
        this.codigoCurso = codigoCurso;
    }

    public LocalDate getFechaCreacion() {
        return fechaCreacion;
    }
    public void setFechaCreacion(LocalDate fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public EstadoCurso getEstado() {
        return estado;
    }
    public void setEstado(EstadoCurso estado) {
        this.estado = estado;
    }

    public List<SesionAprendizaje> getSesiones() {
        return sesiones;
    }
    public void setSesiones(List<SesionAprendizaje> sesiones) {
        this.sesiones = sesiones;
    }

}