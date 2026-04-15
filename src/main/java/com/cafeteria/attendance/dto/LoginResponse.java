package com.cafeteria.attendance.dto;

/**
 * Respuesta del POST /api/auth/login
 *
 * Ejemplo JSON que recibe el frontend:
 * {
 *   "token":    "eyJhbGciOiJIUzI1NiJ9...",
 *   "type":     "Bearer",
 *   "username": "maria.garcia",
 *   "fullName": "María García",
 *   "role":     "EMPLOYEE",
 *   "userId":   "550e8400-e29b-41d4-a716-446655440000"
 * }
 *
 * El frontend guarda el token en localStorage y lo envía en cada
 * request: Authorization: Bearer <token>
 */
public record LoginResponse(
    String token,
    String type,
    String username,
    String fullName,
    String role,
    String userId
) {
    /** Constructor cómodo que fija el tipo siempre en "Bearer". */
    public LoginResponse(String token, String username, String fullName, String role, String userId) {
        this(token, "Bearer", username, fullName, role, userId);
    }
}
