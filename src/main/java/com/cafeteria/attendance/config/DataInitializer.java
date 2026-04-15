package com.cafeteria.attendance.config;

import com.cafeteria.attendance.entity.Role;
import com.cafeteria.attendance.entity.User;
import com.cafeteria.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Se ejecuta automáticamente cada vez que arranca la aplicación.
 *
 * Crea los administradores si aún no existen en la base de datos.
 * Las empleadas NO necesitan cuenta — marcan con nombre libre desde el QR.
 *
 * Administradores:
 * ─────────────────────────────────────────────
 *  username    password         rol
 *  christian   Christian2024!   ADMIN  (dueño)
 *  vicente     Vicente2024!     ADMIN  (socio)
 * ─────────────────────────────────────────────
 *
 * IMPORTANTE: cambia las contraseñas antes de poner en producción.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final UserRepository  userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        createUserIfNotExists("christian", "Christian2024!", "Christian", Role.ADMIN);
        createUserIfNotExists("vicente",   "Vicente2024!",   "Vicente",   Role.ADMIN);

        log.info("─────────────────────────────────────────────");
        log.info("  Administradores listos");
        log.info("  Christian: christian / Christian2024!");
        log.info("  Vicente:   vicente   / Vicente2024!");
        log.info("  CAMBIA LAS CONTRASEÑAS ANTES DE PRODUCCIÓN");
        log.info("─────────────────────────────────────────────");
    }

    private void createUserIfNotExists(String username, String password,
                                       String fullName, Role role) {
        if (!userRepository.existsByUsername(username)) {
            User user = User.builder()
                    .username(username)
                    .passwordHash(passwordEncoder.encode(password))
                    .fullName(fullName)
                    .role(role)
                    .active(true)
                    .build();
            userRepository.save(user);
            log.info("  Usuario creado: {}", username);
        }
    }
}
