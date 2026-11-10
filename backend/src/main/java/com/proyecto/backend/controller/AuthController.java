package com.proyecto.backend.controller;

import com.proyecto.backend.dto.LoginRequest;
import com.proyecto.backend.dto.LoginResponse;
import com.proyecto.backend.dto.RegistroRequest;
import com.proyecto.backend.dto.UsuarioResponse;
import com.proyecto.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "1. Autenticacion", description = "Login con JWT y registro de usuarios (endpoints publicos)")
@SecurityRequirements // publico: sin candado en Swagger
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesion",
            description = "Devuelve el token JWT. Copialo y pegalo en el boton Authorize para probar los demas endpoints.")
    @ApiResponse(responseCode = "200", description = "Credenciales correctas: devuelve el token")
    @ApiResponse(responseCode = "401", description = "Usuario o contrasena incorrectos")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/registro")
    @Operation(summary = "Registrar usuario", description = "Crea un usuario con rol USER.")
    @ApiResponse(responseCode = "201", description = "Usuario creado")
    @ApiResponse(responseCode = "400", description = "Datos invalidos, usuario o correo ya registrados")
    public ResponseEntity<UsuarioResponse> registrar(@Valid @RequestBody RegistroRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request));
    }
}
