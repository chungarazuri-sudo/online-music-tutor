package com.proyecto.backend.controller;

import com.proyecto.backend.dto.PageResponse;
import com.proyecto.backend.entity.Curso;
import com.proyecto.backend.enums.EstadoCurso;
import com.proyecto.backend.service.CursoService;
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
@RequestMapping("/api/cursos")
@Tag(name = "2. Cursos", description = "Programas de estudio de instrumentos musicales")
public class CursoController {

    private final CursoService cursoService;

    public CursoController(CursoService cursoService) {
        this.cursoService = cursoService;
    }

    @GetMapping
    @Operation(summary = "Listar todos los cursos", description = "Sin paginar; se usa para llenar listas desplegables.")
    public ResponseEntity<List<Curso>> listar() {
        return ResponseEntity.ok(cursoService.listarTodas());
    }

    @GetMapping("/paginado")
    @Operation(summary = "Listar cursos paginados",
            description = "Ordenable por: id, nombre, codigoCurso, fechaCreacion, estado. Ejemplo: ?page=0&size=10&sort=nombre,asc")
    public ResponseEntity<PageResponse<Curso>> paginar(
            @Parameter(description = "Texto a buscar en codigo, nombre o descripcion")
            @RequestParam(required = false) @Nullable String buscar,
            @Parameter(description = "Filtrar por estado")
            @RequestParam(required = false) @Nullable EstadoCurso estado,
            @ParameterObject @PageableDefault(size = 10, sort = "nombre", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(cursoService.paginar(buscar, estado, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un curso por id")
    public ResponseEntity<Curso> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(cursoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Registrar curso", description = "El codigo debe ser unico y la fecha de creacion no puede ser futura.")
    public ResponseEntity<Curso> crear(@Valid @RequestBody Curso curso) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cursoService.crear(curso));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar curso")
    public ResponseEntity<Curso> actualizar(@PathVariable Long id, @Valid @RequestBody Curso curso) {
        return ResponseEntity.ok(cursoService.actualizar(id, curso));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar curso (solo ADMIN)", description = "Tambien elimina sus sesiones. Un USER recibe 403.")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        cursoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
