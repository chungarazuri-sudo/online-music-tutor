package com.proyecto.backend.controller;

import com.proyecto.backend.entity.Instrumento;
import com.proyecto.backend.service.InstrumentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/instrumentos")
public class InstrumentoController {

    private final InstrumentoService instrumentoService;

    public InstrumentoController(InstrumentoService instrumentoService) {
        this.instrumentoService = instrumentoService;
    }

    @GetMapping
    public ResponseEntity<List<Instrumento>> listar() {
        return ResponseEntity.ok(instrumentoService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Instrumento> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(instrumentoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<Instrumento> crear(@Valid @RequestBody Instrumento instrumento) {
        Instrumento creado = instrumentoService.crear(instrumento);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Instrumento> actualizar(@PathVariable Long id, @Valid @RequestBody Instrumento instrumento) {
        return ResponseEntity.ok(instrumentoService.actualizar(id, instrumento));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        instrumentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
