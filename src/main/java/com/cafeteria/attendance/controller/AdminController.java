package com.cafeteria.attendance.controller;

import com.cafeteria.attendance.dto.AttendanceResponse;
import com.cafeteria.attendance.dto.CreateUserRequest;
import com.cafeteria.attendance.dto.UserResponse;
import com.cafeteria.attendance.entity.Role;
import com.cafeteria.attendance.entity.User;
import com.cafeteria.attendance.repository.UserRepository;
import com.cafeteria.attendance.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints exclusivos para administradores (rol ADMIN).
 *
 * GET  /api/admin/attendance/today  → todas las marcaciones del día
 * GET  /api/admin/users             → lista todos los empleados
 * POST /api/admin/users             → crea un nuevo empleado
 * PUT  /api/admin/users/{id}/toggle → activa o desactiva un empleado
 */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AttendanceService attendanceService;
    private final UserRepository    userRepository;
    private final PasswordEncoder   passwordEncoder;

    /** Todas las marcaciones de hoy. */
    @GetMapping("/attendance/today")
    public ResponseEntity<List<AttendanceResponse>> todayAll() {
        return ResponseEntity.ok(attendanceService.getAllTodayAttendance());
    }

    /** Lista todos los usuarios (empleados y admins). */
    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> listUsers() {
        List<UserResponse> users = userRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
        return ResponseEntity.ok(users);
    }

    /** Crea un nuevo empleado. username y password son opcionales (empleadas no hacen login). */
    @PostMapping("/users")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest req) {
        // Si no se provee username, generar uno único a partir del nombre
        String username = (req.username() != null && !req.username().isBlank())
                ? req.username()
                : slugify(req.fullName()) + "_" + UUID.randomUUID().toString().substring(0, 6);

        // Si no se provee password, generar uno aleatorio (empleadas no inician sesión)
        String password = (req.password() != null && !req.password().isBlank())
                ? req.password()
                : UUID.randomUUID().toString();

        if (userRepository.existsByUsername(username)) {
            // Muy improbable con UUID, pero por si acaso agregar sufijo extra
            username = username + "_" + UUID.randomUUID().toString().substring(0, 4);
        }

        User user = User.builder()
                .username(username)
                .passwordHash(passwordEncoder.encode(password))
                .fullName(req.fullName())
                .role(Role.EMPLOYEE)
                .active(true)
                .build();

        User saved = userRepository.save(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    /** Convierte un nombre a slug válido como username base. */
    private String slugify(String name) {
        return name.toLowerCase()
                .replaceAll("[áàäâ]", "a").replaceAll("[éèëê]", "e")
                .replaceAll("[íìïî]", "i").replaceAll("[óòöô]", "o")
                .replaceAll("[úùüû]", "u").replaceAll("[ñ]", "n")
                .replaceAll("[^a-z0-9]", ".").replaceAll("\\.{2,}", ".")
                .replaceAll("^\\.|\\.$", "");
    }

    /** Activa o desactiva un empleado. */
    @PutMapping("/users/{id}/toggle")
    public ResponseEntity<UserResponse> toggleUser(@PathVariable java.util.UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Usuario no encontrado."));

        user.setActive(!user.isActive());
        userRepository.save(user);
        return ResponseEntity.ok(toResponse(user));
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getFullName(), u.getRole().name(), u.isActive());
    }
}
