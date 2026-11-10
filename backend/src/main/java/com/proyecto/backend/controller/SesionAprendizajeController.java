package com.proyecto.backend.controller;

import com.proyecto.backend.dto.PageResponse;
import com.proyecto.backend.entity.SesionAprendizaje;
import com.proyecto.backend.enums.EstadoSesion;
import com.proyecto.backend.service.SesionAprendizajeService;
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
@RequestMapping("/api/sesiones")
@Tag(name = "5. Sesiones de aprendizaje", description = "Clases programadas entre un curso y un tutor")
public class SesionAprendizajeController {

    private final SesionAprendizajeService sesionService;

    public SesionAprendizajeController(SesionAprendizajeService sesionService) {
        this.sesionService = sesionService;
    }

    @GetMapping
    @Operation(summary = "Listar todas las sesiones", description = "Sin paginar.")
    public ResponseEntity<List<SesionAprendizaje>> listar() {
        return ResponseEntity.ok(sesionService.listarTodas());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar sesiones paginadas",
            description = "Ordenable por: id, fechaProgramada, fechaRealizada, estado, descripcion. "
                    + "Ejemplo: ?page=0&size=10&sort=fechaProgramada,desc")
    public ResponseEntity<PageResponse<SesionAprendizaje>> paginar(
            @Parameter(description = "Texto a buscar en descripcion, curso o tutor")
            @RequestParam(required = false) @Nullable String buscar,
            @Parameter(description = "Filtrar por estado")
            @RequestParam(required = false) @Nullable EstadoSesion estado,
            @ParameterObject @PageableDefault(size = 10, sort = "fechaProgramada", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(sesionService.paginar(buscar, estado, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener una sesion por id")
    public ResponseEntity<SesionAprendizaje> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(sesionService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Programar sesion",
            description = "Curso, tutor e instrumentos se envian solo por id. No se permiten cursos INACTIVOS. "
                    + "Si el estado es COMPLETADA la fecha realizada es obligatoria.")
    public ResponseEntity<SesionAprendizaje> crear(@Valid @RequestBody SesionAprendizaje sesion) {
        return ResponseEntity.status(HttpStatus.CREATED).body(sesionService.crear(sesion));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar sesion")
    public ResponseEntity<SesionAprendizaje> actualizar(@PathVariable Long id, @Valid @RequestBody SesionAprendizaje sesion) {
        return ResponseEntity.ok(sesionService.actualizar(id, sesion));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar sesion (solo ADMIN)", description = "Un USER recibe 403.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        sesionService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
