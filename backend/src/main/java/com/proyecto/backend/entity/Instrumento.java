package com.proyecto.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

// Evita el error 500 al serializar a JSON los proxies LAZY de Hibernate
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "instrumentos")
public class Instrumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Schema(accessMode = Schema.AccessMode.READ_ONLY, example = "1")
    private @Nullable Long id;

    @NotBlank(message = "El codigo del instrumento es obligatorio")
    @Size(max = 30, message = "El codigo no puede superar los 30 caracteres")
    @Column(unique = true, nullable = false)
    @Schema(example = "INST-001")
    private @Nullable String codigo;

    @NotBlank(message = "El nombre del instrumento es obligatorio")
    @Size(max = 100, message = "El nombre no puede superar los 100 caracteres")
    @Schema(example = "Afinador Korg")
    private @Nullable String nombre;

    @NotNull(message = "El stock es obligatorio")
    @PositiveOrZero(message = "El stock no puede ser negativo")
    @Schema(example = "20")
    private @Nullable Integer stock;

    @NotNull(message = "El precio es obligatorio")
    @Positive(message = "El precio debe ser mayor a 0")
    @Schema(example = "15.5")
    private @Nullable Double precio;

    @JsonIgnore
    @ManyToMany(mappedBy = "instrumentos")
    private List<SesionAprendizaje> sesiones = new ArrayList<>();

    public Instrumento() {
    }

    public @Nullable Long getId() {
        return id;
    }

    public void setId(@Nullable Long id) {
        this.id = id;
    }

    public @Nullable String getCodigo() {
        return codigo;
    }

    public void setCodigo(@Nullable String codigo) {
        this.codigo = codigo;
    }

    public @Nullable String getNombre() {
        return nombre;
    }

    public void setNombre(@Nullable String nombre) {
        this.nombre = nombre;
    }

    public @Nullable Integer getStock() {
        return stock;
    }

    public void setStock(@Nullable Integer stock) {
        this.stock = stock;
    }

    public @Nullable Double getPrecio() {
        return precio;
    }

    public void setPrecio(@Nullable Double precio) {
        this.precio = precio;
    }

    public List<SesionAprendizaje> getSesiones() {
        return sesiones;
    }

    public void setSesiones(List<SesionAprendizaje> sesiones) {
        this.sesiones = sesiones;
    }
}
