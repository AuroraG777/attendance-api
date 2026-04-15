package com.cafeteria.attendance.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

/**
 * Cuerpo del request POST /api/attendance
 *
 * Ejemplo JSON:
 * {
 *   "type":      "CHECK_IN",
 *   "latitude":  -33.437208,
 *   "longitude": -70.650450,
 *   "qrToken":   "abc123xyz"
 * }
 */
public record AttendanceRequest(

    @NotBlank(message = "El tipo de marcación es obligatorio (CHECK_IN o CHECK_OUT)")
    String type,

    @NotNull(message = "La latitud es obligatoria")
    @DecimalMin(value = "-90.0", message = "Latitud inválida (mín. -90)")
    @DecimalMax(value = "90.0",  message = "Latitud inválida (máx. 90)")
    BigDecimal latitude,

    @NotNull(message = "La longitud es obligatoria")
    @DecimalMin(value = "-180.0", message = "Longitud inválida (mín. -180)")
    @DecimalMax(value = "180.0",  message = "Longitud inválida (máx. 180)")
    BigDecimal longitude,

    @NotBlank(message = "El token QR es obligatorio")
    String qrToken
) {}
