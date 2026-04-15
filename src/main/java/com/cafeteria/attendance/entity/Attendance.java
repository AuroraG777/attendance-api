package com.cafeteria.attendance.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Registro inmutable de una marcación de asistencia.
 * Cada vez que un empleado presiona "Marcar entrada" o "Marcar salida",
 * se crea una fila en esta tabla.
 *
 * Los campos GPS y qrToken quedan guardados para auditoría futura.
 */
@Entity
@Table(name = "attendance")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attendance {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    /**
     * Relación ManyToOne: un usuario puede tener muchas asistencias.
     * FetchType.LAZY = solo se carga el User cuando se accede explícitamente
     * (mejor rendimiento).
     */
    /** Cuenta del sistema (solo para flujo autenticado; null en marcación rápida por QR). */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = true)
    private User user;

    /** Nombre escrito libremente en el formulario QR (usado cuando no hay cuenta). */
    @Column(name = "employee_name", length = 100)
    private String employeeName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttendanceType type;

    /** Momento exacto en que el empleado marcó (zona horaria del servidor). */
    @Column(name = "recorded_at", nullable = false)
    @Builder.Default
    private LocalDateTime recordedAt = LocalDateTime.now();

    /** Coordenadas GPS (opcionales — el dispositivo puede no tener GPS). */
    @Column(precision = 9, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 9, scale = 6)
    private BigDecimal longitude;

    /**
     * Token QR que el empleado presentó al marcar.
     * Se guarda para auditoría (¿alguien marcó sin estar en el local?).
     */
    @Column(name = "qr_token", nullable = false, length = 20)
    private String qrToken;

    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
