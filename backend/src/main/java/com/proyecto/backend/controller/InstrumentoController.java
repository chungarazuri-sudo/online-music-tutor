package com.proyecto.backend.controller;

import com.proyecto.backend.dto.PageResponse;
import com.proyecto.backend.entity.Instrumento;
import com.proyecto.backend.service.InstrumentoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/instrumentos")
@Tag(name = "4. Instrumentos", description = "Equipos y herramientas usados en las tutorias")
public class InstrumentoController {

    private final InstrumentoService instrumentoService;

    public InstrumentoController(InstrumentoService instrumentoService) {
        this.instrumentoService = instrumentoService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los instrumentos", description = "Sin paginar; se usa para llenar listas de seleccion.")
    public ResponseEntity<List<Instrumento>> listar() {
        return ResponseEntity.ok(instrumentoService.listarTodos());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar instrumentos paginados",
            description = "Ordenable por: id, codigo, nombre, stock, precio. Ejemplo: ?page=0&size=10&sort=nombre,asc")
    public ResponseEntity<PageResponse<Instrumento>> paginar(
            @Parameter(description = "Texto a buscar en codigo o nombre")
            @RequestParam(required = false) @Nullable String buscar,
            @ParameterObject @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(instrumentoService.paginar(buscar, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un instrumento por id")
    public ResponseEntity<Instrumento> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(instrumentoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Registrar instrumento", description = "El codigo debe ser unico; stock >= 0 y precio > 0.")
    public ResponseEntity<Instrumento> crear(@Valid @RequestBody Instrumento instrumento) {
        return ResponseEntity.status(HttpStatus.CREATED).body(instrumentoService.crear(instrumento));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar instrumento")
    public ResponseEntity<Instrumento> actualizar(@PathVariable Long id, @Valid @RequestBody Instrumento instrumento) {
        return ResponseEntity.ok(instrumentoService.actualizar(id, instrumento));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar instrumento (solo ADMIN)",
            description = "No se puede eliminar si esta asignado a sesiones (400). Un USER recibe 403.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        instrumentoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
