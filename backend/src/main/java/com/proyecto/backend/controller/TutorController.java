package com.proyecto.backend.controller;

import com.proyecto.backend.dto.PageResponse;
import com.proyecto.backend.entity.Tutor;
import com.proyecto.backend.service.TutorService;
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
@RequestMapping("/api/tutors")
@Tag(name = "3. Tutors", description = "Profesores que imparten las sesiones")
public class TutorController {

    private final TutorService tutorService;

    public TutorController(TutorService tutorService) {
        this.tutorService = tutorService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los tutors", description = "Sin paginar; se usa para llenar listas desplegables.")
    public ResponseEntity<List<Tutor>> listar() {
        return ResponseEntity.ok(tutorService.listarTodos());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar tutors paginados",
            description = "Ordenable por: id, nombre, especialidad, telefono, email. Ejemplo: ?page=0&size=10&sort=nombre,asc")
    public ResponseEntity<PageResponse<Tutor>> paginar(
            @Parameter(description = "Texto a buscar en nombre, especialidad, correo o telefono")
            @RequestParam(required = false) @Nullable String buscar,
            @ParameterObject @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(tutorService.paginar(buscar, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un tutor por id")
    public ResponseEntity<Tutor> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(tutorService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Registrar tutor", description = "El telefono debe tener 9 digitos.")
    public ResponseEntity<Tutor> crear(@Valid @RequestBody Tutor tutor) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tutorService.crear(tutor));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar tutor")
    public ResponseEntity<Tutor> actualizar(@PathVariable Long id, @Valid @RequestBody Tutor tutor) {
        return ResponseEntity.ok(tutorService.actualizar(id, tutor));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar tutor (solo ADMIN)", description = "Tambien elimina sus sesiones. Un USER recibe 403.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        tutorService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
