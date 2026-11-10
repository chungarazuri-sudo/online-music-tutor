package com.proyecto.backend.config;

import com.proyecto.backend.entity.Usuario;
import com.proyecto.backend.enums.Rol;
import com.proyecto.backend.repository.UsuarioRepository;
import com.proyecto.backend.util.Nulos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Al iniciar la aplicacion garantiza que exista un usuario administrador.
 * <ul>
 *   <li>Si no existe, lo crea con las credenciales de app.admin.* (por defecto admin / admin123).</li>
 *   <li>Si ya existe (por ejemplo, registrado en la T1/T2), solo le asigna el rol ADMIN;
 *       su contrasena no se modifica.</li>
 * </ul>
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminUsername;
    private final String adminPassword;
    private final String adminEmail;

    public DataInitializer(UsuarioRepository usuarioRepository,
                           PasswordEncoder passwordEncoder,
                           @Value("${app.admin.username}") String adminUsername,
                           @Value("${app.admin.password}") String adminPassword,
                           @Value("${app.admin.email}") String adminEmail) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminUsername = adminUsername;
        this.adminPassword = adminPassword;
        this.adminEmail = adminEmail;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Logger log = LoggerFactory.getLogger(DataInitializer.class);
        Usuario existente = usuarioRepository.findByUsername(adminUsername).orElse(null);

        if (existente == null) {
            String hash = Nulos.noNulo(passwordEncoder.encode(adminPassword));
            usuarioRepository.save(new Usuario(adminUsername, hash, adminEmail, Rol.ADMIN));
            log.info("Usuario administrador '{}' creado", adminUsername);
        } else if (existente.getRol() != Rol.ADMIN) {
            existente.setRol(Rol.ADMIN);
            usuarioRepository.save(existente);
            log.info("Usuario '{}' promovido a ADMIN", adminUsername);
        }
    }
}
