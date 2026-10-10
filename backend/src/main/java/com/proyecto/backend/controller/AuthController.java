package com.proyecto.backend.controller;

import com.proyecto.backend.dto.LoginRequest;
import com.proyecto.backend.dto.LoginResponse;
import com.proyecto.backend.dto.RegistroRequest;
import com.proyecto.backend.entity.Usuario;
import com.proyecto.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/registro")
    public ResponseEntity<Usuario> registrar(@Valid @RequestBody RegistroRequest request) {
        Usuario usuario = authService.registrar(request);
        usuario.setPassword(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(usuario);
    }
}
