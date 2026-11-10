package com.proyecto.backend.service;

import com.proyecto.backend.dto.LoginRequest;
import com.proyecto.backend.dto.LoginResponse;
import com.proyecto.backend.dto.RegistroRequest;
import com.proyecto.backend.dto.UsuarioResponse;
import com.proyecto.backend.entity.Usuario;
import com.proyecto.backend.enums.Rol;
import com.proyecto.backend.exception.BusinessException;
import com.proyecto.backend.repository.UsuarioRepository;
import com.proyecto.backend.security.JwtUtil;
import com.proyecto.backend.util.Nulos;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(AuthenticationManager authenticationManager,
                       UsuarioRepository usuarioRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Verifica usuario y contrasena (BCrypt) y devuelve un JWT.
     * Si las credenciales no son correctas Spring lanza BadCredentialsException (401).
     */
    public LoginResponse login(LoginRequest request) {
        String username = Paginacion.requerido(Paginacion.recortar(request.username()), "username");
        String password = Paginacion.requerido(request.password(), "password");

        Authentication autenticacion = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password));

        if (!(autenticacion.getPrincipal() instanceof UserDetails usuario)) {
            throw new BadCredentialsException("Usuario o contrasena incorrectos");
        }
        Usuario registrado = usuarioRepository.findByUsername(usuario.getUsername()).orElse(null);
        Rol rol = Rol.USER;
        if (registrado != null) {
            rol = registrado.getRol();
        }
        JwtUtil.TokenGenerado token = jwtUtil.generateToken(usuario);
        return new LoginResponse(token.token(), usuario.getUsername(), rol, token.expiraEn());
    }

    /** Registra un usuario nuevo con rol USER. Usuario y correo deben ser unicos. */
    @Transactional
    public UsuarioResponse registrar(RegistroRequest request) {
        String username = Paginacion.requerido(Paginacion.recortar(request.username()), "username");
        String email = Nulos.noNulo(
                Paginacion.requerido(Paginacion.recortar(request.email()), "email").toLowerCase(Locale.ROOT));
        String password = Paginacion.requerido(request.password(), "password");

        if (usuarioRepository.existsByUsernameIgnoreCase(username)) {
            throw new BusinessException("El nombre de usuario ya esta en uso");
        }
        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new BusinessException("El correo ya esta registrado");
        }

        String hash = Nulos.noNulo(passwordEncoder.encode(password));
        Usuario usuario = usuarioRepository.save(new Usuario(username, hash, email, Rol.USER));
        return UsuarioResponse.de(usuario);
    }
}
