package com.proyecto.backend.controller;

import com.proyecto.backend.entity.SesionAprendizaje;
import com.proyecto.backend.service.SesionAprendizajeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sesiones")
public class SesionAprendizajeController {

    private final SesionAprendizajeService sesionService;

    public SesionAprendizajeController(SesionAprendizajeService sesionService) {
        this.sesionService = sesionService;
    }

    @GetMapping
    public ResponseEntity<List<SesionAprendizaje>> listar() {
        return ResponseEntity.ok(sesionService.listarTodas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<SesionAprendizaje> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(sesionService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<SesionAprendizaje> crear(@Valid @RequestBody SesionAprendizaje sesion) {
        SesionAprendizaje creada = sesionService.crear(sesion);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SesionAprendizaje> actualizar(@PathVariable Long id, @Valid @RequestBody SesionAprendizaje sesion) {
        return ResponseEntity.ok(sesionService.actualizar(id, sesion));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        sesionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
