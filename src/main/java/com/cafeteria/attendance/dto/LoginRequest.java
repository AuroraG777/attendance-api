package com.cafeteria.attendance.dto;

import jakarta.validation.constraints.NotBlank;

/**
 * Cuerpo del request POST /api/auth/login
 *
 * Ejemplo JSON:
 * {
 *   "username": "maria.garcia",
 *   "password": "empleado123"
 * }
 */
public record LoginRequest(

    @NotBlank(message = "El username es obligatorio")
    String username,

    @NotBlank(message = "La contraseña es obligatoria")
    String password
) {}
