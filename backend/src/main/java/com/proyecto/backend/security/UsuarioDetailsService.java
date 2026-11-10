package com.proyecto.backend.security;

import com.proyecto.backend.entity.Usuario;
import com.proyecto.backend.repository.UsuarioRepository;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Implementacion de UserDetailsService requerida por Spring Security
 * para autenticar contra la tabla de usuarios de la base de datos.
 * El rol del usuario se convierte en la autoridad ROLE_ADMIN o ROLE_USER.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByUsername(username).orElse(null);
        if (usuario == null) {
            throw new UsernameNotFoundException("Usuario no encontrado: " + username);
        }
        return new User(usuario.getUsername(), usuario.getPassword(),
                AuthorityUtils.createAuthorityList("ROLE_" + usuario.getRol().name()));
    }
}
