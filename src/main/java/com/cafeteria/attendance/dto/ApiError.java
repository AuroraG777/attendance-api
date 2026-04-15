package com.cafeteria.attendance.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Estructura de error estándar para TODOS los endpoints.
 *
 * Cuando algo sale mal, el frontend siempre recibe este formato:
 * {
 *   "timestamp": "2024-11-15T08:30:00",
 *   "status":    401,
 *   "error":     "No autorizado",
 *   "message":   "Credenciales inválidas",
 *   "path":      "/api/auth/login",
 *   "details":   null   ← solo aparece si hay errores de validación
 * }
 *
 * @JsonInclude(NON_NULL) = los campos null no se incluyen en el JSON
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiError(
    LocalDateTime timestamp,
    int           status,
    String        error,
    String        message,
    String        path,
    List<String>  details         // errores de validación de campos
) {
    /** Constructor para errores simples sin detalle de campos. */
    public ApiError(int status, String error, String message, String path) {
        this(LocalDateTime.now(), status, error, message, path, null);
    }

    /** Constructor para errores de validación con lista de detalles. */
    public ApiError(int status, String error, String message, String path, List<String> details) {
        this(LocalDateTime.now(), status, error, message, path, details);
    }
}
