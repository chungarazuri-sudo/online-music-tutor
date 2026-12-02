package com.proyecto.backend.security;

import com.proyecto.backend.util.Nulos;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro ejecutado una vez por cada request. Extrae el token JWT del header
 * "Authorization: Bearer &lt;token&gt;", lo valida y, si es correcto, autentica
 * al usuario en el SecurityContext de Spring.
 * Si el token falta o es invalido la peticion sigue sin autenticar y Spring Security
 * responde 401 en las rutas protegidas.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private static final String BEARER = "Bearer ";

    private final JwtUtil jwtUtil;
    private final UsuarioDetailsService usuarioDetailsService;

    public JwtAuthFilter(JwtUtil jwtUtil, UsuarioDetailsService usuarioDetailsService) {
        this.jwtUtil = jwtUtil;
        this.usuarioDetailsService = usuarioDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = Nulos.texto(request.getHeader(HttpHeaders.AUTHORIZATION));

        if (authHeader.startsWith(BEARER)) {
            try {
                String username = jwtUtil.validarYObtenerUsuario(authHeader.substring(BEARER.length()));
                UserDetails userDetails = usuarioDetailsService.loadUserByUsername(username);
                // Las credenciales no se guardan en el contexto: el token ya fue verificado
                UsernamePasswordAuthenticationToken authToken = UsernamePasswordAuthenticationToken.authenticated(
                        userDetails, "", userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            } catch (RuntimeException ignored) {
                // Token expirado, mal firmado o de un usuario que ya no existe: queda sin autenticar
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }
}


