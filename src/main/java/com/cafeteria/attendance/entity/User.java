package com.cafeteria.attendance.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

/**
 * Representa a un usuario del sistema (empleado o administrador).
 *
 * Implementa UserDetails para integrarse directamente con Spring Security:
 * cuando se autentica, Spring usa esta entidad para verificar credenciales
 * y cargar los roles sin necesidad de capas extra.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * Guardamos el hash BCrypt, NUNCA la contraseña en texto plano.
     * Spring Security compara automáticamente con BCryptPasswordEncoder.
     */
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    /**
     * @Enumerated(STRING) guarda "EMPLOYEE" o "ADMIN" en la columna.
     * El CHECK CONSTRAINT en PostgreSQL refuerza los valores válidos.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;

    @Column(nullable = false)
    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    // ─── UserDetails: Spring Security usa estos métodos ─────────────────

    /**
     * Devuelve los roles del usuario como GrantedAuthority.
     * El prefijo "ROLE_" es requerido por Spring Security para @PreAuthorize.
     * Ejemplo: role ADMIN → authority "ROLE_ADMIN"
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /** Spring Security llama a este método para verificar la contraseña. */
    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /** Un empleado desactivado no puede iniciar sesión. */
    @Override
    public boolean isAccountNonLocked() {
        return active;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return active;
    }
}
