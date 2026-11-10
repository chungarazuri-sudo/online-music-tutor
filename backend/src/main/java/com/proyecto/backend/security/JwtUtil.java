package com.proyecto.backend.security;

import com.proyecto.backend.util.Nulos;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Genera y valida los tokens JWT usados para la autenticacion basada en token.
 * El token lleva el usuario (subject), el rol (claim "rol"), la fecha de emision y la de expiracion.
 */
@Component
public class JwtUtil {

    private static final String CLAIM_ROL = "rol";
    private static final String PREFIJO_ROL = "ROLE_";

    private final SecretKey signingKey;
    private final long expirationMs;

    public JwtUtil(@Value("${app.jwt.secret}") String secret,
                   @Value("${app.jwt.expiration-ms}") long expirationMs) {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        if (keyBytes.length < 32) {
            throw new IllegalStateException("app.jwt.secret debe tener al menos 32 caracteres");
        }
        this.signingKey = Nulos.noNulo(Keys.hmacShaKeyFor(keyBytes));
        this.expirationMs = expirationMs;
    }

    /** Genera un token para el usuario. Devuelve el token y su fecha de expiracion. */
    public TokenGenerado generateToken(UserDetails userDetails) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        String token = Jwts.builder()
                .setSubject(userDetails.getUsername())
                .claim(CLAIM_ROL, rolDe(userDetails))
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(signingKey, SignatureAlgorithm.HS256)
                .compact();
        return new TokenGenerado(Nulos.noNulo(token), expiry.getTime());
    }

    /**
     * Valida firma y expiracion y devuelve el usuario del token.
     * Lanza una excepcion si el token es invalido o expiro.
     */
    public String validarYObtenerUsuario(@Nullable String token) {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("Token vacio");
        }
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(signingKey)
                .build()
                .parseClaimsJws(token.trim())
                .getBody();
        String username = claims.getSubject();
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El token no indica el usuario");
        }
        return username;
    }

    /** "ROLE_ADMIN" -> "ADMIN". Si no tiene rol se considera USER. */
    private static String rolDe(UserDetails userDetails) {
        for (GrantedAuthority autoridad : userDetails.getAuthorities()) {
            String nombre = autoridad.getAuthority();
            if (nombre.startsWith(PREFIJO_ROL)) {
                return Nulos.noNulo(nombre.substring(PREFIJO_ROL.length()));
            }
        }
        return "USER";
    }

    /** Token firmado y su expiracion en milisegundos (epoch). */
    public record TokenGenerado(String token, long expiraEn) {
    }
}
