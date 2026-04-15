package com.cafeteria.attendance.controller;

import com.cafeteria.attendance.dto.AttendanceRequest;
import com.cafeteria.attendance.dto.AttendanceResponse;
import com.cafeteria.attendance.dto.QuickMarkRequest;
import com.cafeteria.attendance.entity.Role;
import com.cafeteria.attendance.entity.User;
import com.cafeteria.attendance.repository.UserRepository;
import com.cafeteria.attendance.service.AttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final UserRepository    userRepository;

    /** POST /api/attendance — marcar con JWT (flujo normal de la app) */
    @PostMapping
    public ResponseEntity<AttendanceResponse> mark(
            @Valid @RequestBody AttendanceRequest request,
            Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.markAttendance(user, request));
    }

    /** GET /api/attendance/today — mis marcaciones del día (requiere JWT) */
    @GetMapping("/today")
    public ResponseEntity<List<AttendanceResponse>> myToday(Authentication authentication) {
        User user = (User) authentication.getPrincipal();
        return ResponseEntity.ok(attendanceService.getMyTodayAttendance(user));
    }

    /**
     * GET /api/attendance/employees — lista de empleadas activas para el dropdown de /registro.
     * Público: no requiere login.
     */
    @GetMapping("/employees")
    public ResponseEntity<List<Map<String, Object>>> listEmployees() {
        List<Map<String, Object>> employees = userRepository
                .findByRoleAndActiveTrue(Role.EMPLOYEE)
                .stream()
                .map(u -> Map.<String, Object>of("id", u.getId(), "fullName", u.getFullName()))
                .toList();
        return ResponseEntity.ok(employees);
    }

    /**
     * POST /api/attendance/quick — marcar escaneando el QR (SIN contraseña).
     *
     * El token QR rotante actúa como segundo factor:
     * solo alguien físicamente presente puede escanearlo.
     * El GPS confirma la ubicación.
     *
     * Body: { username, type, latitude, longitude, qrToken }
     */
    @PostMapping("/quick")
    public ResponseEntity<AttendanceResponse> quickMark(
            @Valid @RequestBody QuickMarkRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(attendanceService.quickMark(request));
    }
}
