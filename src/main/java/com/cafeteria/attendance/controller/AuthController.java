package com.cafeteria.attendance.controller;

import com.cafeteria.attendance.dto.LoginRequest;
import com.cafeteria.attendance.dto.LoginResponse;
import com.cafeteria.attendance.entity.User;
import com.cafeteria.attendance.service.JwtService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

/**
 * Controlador de autenticación.
 *
 * Endpoint disponible:
 * ────────────────────────────────────────────────────
 * POST /api/auth/login   → devuelve JWT + datos del usuario
 * GET  /api/auth/me      → devuelve datos del usuario autenticado
 * ────────────────────────────────────────────────────
 *
 * Este endpoint es público (ver SecurityConfig).
 * Todos los demás requieren el JWT en el header Authorization.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService            jwtService;

    /**
     * POST /api/auth/login
     *
     * Request body:
     * {
     *   "username": "maria.garcia",
     *   "password": "empleado123"
     * }
     *
     * Response 200:
     * {
     *   "token":    "eyJhbGci...",
     *   "type":     "Bearer",
     *   "username": "maria.garcia",
     *   "fullName": "María García",
     *   "role":     "EMPLOYEE",
     *   "userId":   "uuid..."
     * }
     *
     * Response 401: credenciales inválidas
     * Response 403: cuenta desactivada
     */
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {

        // 1. Autenticar con Spring Security
        //    Si falla → lanza BadCredentialsException → GlobalExceptionHandler responde 401
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );

        // 2. El principal es nuestro User (implementa UserDetails)
        User user = (User) authentication.getPrincipal();

        // 3. Generar JWT con los datos del usuario
        String token = jwtService.generateToken(user);

        // 4. Devolver token + datos básicos al frontend
        return ResponseEntity.ok(new LoginResponse(
                token,
                user.getUsername(),
                user.getFullName(),
                user.getRole().name(),
                user.getId().toString()
        ));
    }

    /**
     * GET /api/auth/me
     *
     * Retorna los datos del usuario autenticado.
     * Útil para que el frontend verifique que el token sigue siendo válido
     * y obtenga datos actualizados del perfil.
     *
     * Requiere: Authorization: Bearer <token>
     */
    @GetMapping("/me")
    public ResponseEntity<LoginResponse> me(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        // Generamos un nuevo token refrescado
        String token = jwtService.generateToken(user);
        return ResponseEntity.ok(new LoginResponse(
                token,
                user.getUsername(),
                user.getFullName(),
                user.getRole().name(),
                user.getId().toString()
        ));
    }
}
