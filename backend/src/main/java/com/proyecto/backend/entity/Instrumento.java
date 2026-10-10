package com.proyecto.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.util.List;

// Evita el error 500 al serializar a JSON los proxies LAZY de Hibernate
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "instrumentos")
public class Instrumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El codigo del instrumento es obligatorio")
    @Column(unique = true, nullable = false)
    private String codigo;

    @NotBlank(message = "El nombre del instrumento es obligatorio")
    private String nombre;

    @PositiveOrZero(message = "El stock no puede ser negativo")
    private Integer stock;

    @Positive(message = "El precio debe ser mayor a 0")
    private Double precio;

    @JsonIgnore
    @ManyToMany(mappedBy = "instrumentos")
    private List<SesionAprendizaje> sesiones;
    public Instrumento() {}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }
    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNombre() {
        return nombre;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Integer getStock() {
        return stock;
    }
    public void setStock(Integer stock) {
        this.stock = stock;
    }

    public Double getPrecio() {
        return precio;
    }
    public void setPrecio(Double precio) {
        this.precio = precio;
    }

    public List<SesionAprendizaje> getSesiones() {
        return sesiones;
    }
    public void setSesiones(List<SesionAprendizaje> sesiones) {
        this.sesiones = sesiones;
    }

}