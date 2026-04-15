package com.cafeteria.attendance.dto;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Respuesta para registros de asistencia.
 *
 * Ejemplo JSON:
 * {
 *   "id":         "550e8400-...",
 *   "type":       "CHECK_IN",
 *   "recordedAt": "2024-11-15T08:05:32",
 *   "username":   "maria.garcia",
 *   "fullName":   "María García"
 * }
 */
public record AttendanceResponse(
    UUID          id,
    String        type,
    LocalDateTime recordedAt,
    String        username,
    String        fullName
) {}
