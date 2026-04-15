package com.cafeteria.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * Request para marcar asistencia escaneando el QR.
 * No requiere cuenta ni contraseña.
 *
 * El token QR (rotante cada 60 seg) verifica presencia física en el local.
 * GPS es opcional: se guarda si está disponible, pero no bloquea el registro.
 */
public record QuickMarkRequest(

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    String employeeName,

    @NotBlank(message = "El tipo es obligatorio (CHECK_IN o CHECK_OUT)")
    String type,

    /** Latitud GPS (null si el dispositivo no tiene GPS). */
    BigDecimal latitude,

    /** Longitud GPS (null si el dispositivo no tiene GPS). */
    BigDecimal longitude,

    @NotBlank(message = "El token QR es obligatorio")
    String qrToken
) {}
