package com.cafeteria.attendance.service;

import com.cafeteria.attendance.dto.AttendanceRequest;
import com.cafeteria.attendance.dto.AttendanceResponse;
import com.cafeteria.attendance.dto.QuickMarkRequest;
import com.cafeteria.attendance.entity.AppConfig;
import com.cafeteria.attendance.entity.Attendance;
import com.cafeteria.attendance.entity.AttendanceType;
import com.cafeteria.attendance.entity.User;
import com.cafeteria.attendance.repository.AppConfigRepository;
import com.cafeteria.attendance.repository.AttendanceRepository;
import com.cafeteria.attendance.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final AppConfigRepository  appConfigRepository;
    private final UserRepository       userRepository;
    private final QrService            qrService;

    // ─── Marcar con JWT (flujo normal) ───────────────────────────────────────

    @Transactional
    public AttendanceResponse markAttendance(User user, AttendanceRequest request) {
        AttendanceType type = parseType(request.type());
        if (!qrService.isValidToken(request.qrToken())) {
            throw new IllegalStateException("Token QR inválido o expirado. Escanea el código nuevamente.");
        }
        validateLocation(request.latitude(), request.longitude());
        checkDuplicates(user, type);

        Attendance saved = attendanceRepository.save(Attendance.builder()
                .user(user).type(type)
                .latitude(request.latitude()).longitude(request.longitude())
                .qrToken(request.qrToken()).build());

        log.info("Asistencia: {} → {} a las {}", user.getUsername(), type, saved.getRecordedAt());
        return toResponse(saved);
    }

    // ─── Marcar con QR escaneado (sin contraseña) ────────────────────────────

    @Transactional
    public AttendanceResponse quickMark(QuickMarkRequest request) {

        // 1. Validar token QR
        if (!qrService.isValidToken(request.qrToken())) {
            throw new IllegalStateException("El código QR expiró. Escanea el QR de la pantalla nuevamente.");
        }

        // 2. Normalizar nombre
        String nombre = request.employeeName().trim();

        // 3. Validar duplicados por nombre
        AttendanceType type = parseType(request.type());
        checkDuplicatesByName(nombre, type);

        // 4. Guardar (sin user_id; GPS opcional)
        Attendance saved = attendanceRepository.save(Attendance.builder()
                .employeeName(nombre)
                .type(type)
                .latitude(request.latitude())
                .longitude(request.longitude())
                .qrToken(request.qrToken())
                .build());

        log.info("Marcación rápida: {} → {} a las {}", nombre, type, saved.getRecordedAt());
        return toResponse(saved);
    }

    // ─── Consultas ───────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getMyTodayAttendance(User user) {
        return attendanceRepository
                .findByUserAndDateRange(user, startOfDay(), endOfDay())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAllTodayAttendance() {
        return attendanceRepository
                .findTodayAttendances(startOfDay(), endOfDay())
                .stream().map(this::toResponse).toList();
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private void checkDuplicates(User user, AttendanceType type) {
        List<Attendance> today = attendanceRepository.findByUserAndDateRange(user, startOfDay(), endOfDay());

        if (today.stream().anyMatch(a -> a.getType() == type)) {
            String label = type == AttendanceType.CHECK_IN ? "entrada" : "salida";
            throw new IllegalStateException("Ya tienes registrada la " + label + " de hoy.");
        }
        if (type == AttendanceType.CHECK_OUT && today.stream().noneMatch(a -> a.getType() == AttendanceType.CHECK_IN)) {
            throw new IllegalStateException("Debes marcar entrada antes de marcar salida.");
        }
    }

    private void checkDuplicatesByName(String nombre, AttendanceType type) {
        List<Attendance> today = attendanceRepository.findByEmployeeNameAndDateRange(nombre, startOfDay(), endOfDay());

        // Cooldown: no permitir dos marcaciones en menos de 2 minutos (evita doble envío)
        today.stream()
             .max(Comparator.comparing(Attendance::getRecordedAt))
             .ifPresent(last -> {
                 long segundos = Duration.between(last.getRecordedAt(), LocalDateTime.now()).getSeconds();
                 if (segundos < 120) {
                     throw new IllegalStateException(
                         "Espera " + (120 - segundos) + " segundos antes de volver a marcar.");
                 }
             });

        if (today.stream().anyMatch(a -> a.getType() == type)) {
            String label = type == AttendanceType.CHECK_IN ? "entrada" : "salida";
            throw new IllegalStateException("Ya tienes registrada la " + label + " de hoy.");
        }
        if (type == AttendanceType.CHECK_OUT && today.stream().noneMatch(a -> a.getType() == AttendanceType.CHECK_IN)) {
            throw new IllegalStateException("Debes marcar entrada antes de marcar salida.");
        }
    }

    private void validateLocation(BigDecimal latitude, BigDecimal longitude) {
        double officeLat     = Double.parseDouble(getConfig("location_lat"));
        double officeLng     = Double.parseDouble(getConfig("location_lng"));
        double allowedMeters = Double.parseDouble(getConfig("allowed_radius_m"));
        double distance      = haversineMeters(latitude.doubleValue(), longitude.doubleValue(), officeLat, officeLng);

        if (distance > allowedMeters) {
            throw new IllegalStateException(String.format(
                    "Estás fuera del rango permitido (%.0f m del local, máximo %.0f m).",
                    distance, allowedMeters));
        }
    }

    private AttendanceType parseType(String raw) {
        try {
            return AttendanceType.valueOf(raw.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException("Tipo inválido: '" + raw + "'. Use CHECK_IN o CHECK_OUT.");
        }
    }

    private String getConfig(String key) {
        return appConfigRepository.findById(key)
                .map(AppConfig::getValue)
                .orElseThrow(() -> new IllegalStateException("Configuración faltante: " + key));
    }

    private double haversineMeters(double lat1, double lon1, double lat2, double lon2) {
        final double R = 6_371_000.0;
        double phi1 = Math.toRadians(lat1), phi2 = Math.toRadians(lat2);
        double dPhi = Math.toRadians(lat2 - lat1), dLambda = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dPhi/2) * Math.sin(dPhi/2)
                 + Math.cos(phi1) * Math.cos(phi2) * Math.sin(dLambda/2) * Math.sin(dLambda/2);
        return R * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
    }

    private AttendanceResponse toResponse(Attendance a) {
        // Para marcaciones rápidas por QR no hay usuario en DB; usar employeeName
        String username = a.getUser() != null ? a.getUser().getUsername() : a.getEmployeeName();
        String fullName = a.getUser() != null ? a.getUser().getFullName()  : a.getEmployeeName();
        return new AttendanceResponse(a.getId(), a.getType().name(), a.getRecordedAt(), username, fullName);
    }

    private LocalDateTime startOfDay() { return LocalDate.now().atStartOfDay(); }
    private LocalDateTime endOfDay()   { return LocalDate.now().atTime(23, 59, 59); }
}
