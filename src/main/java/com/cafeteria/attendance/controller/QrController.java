package com.cafeteria.attendance.controller;

import com.cafeteria.attendance.service.QrService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Endpoint público para obtener el token QR vigente.
 *
 * Este endpoint NO requiere autenticación (ver SecurityConfig).
 * Lo usa la pantalla del local para mostrar el QR que los
 * empleados deben escanear al marcar asistencia.
 *
 * ─────────────────────────────────────────────────────────
 * GET /api/qr/current  → token QR activo (rota cada 5 min)
 * ─────────────────────────────────────────────────────────
 *
 * Response 200:
 * {
 *   "token": "ABC123XYZ456DEFG"
 * }
 */
@RestController
@RequestMapping("/api/qr")
@RequiredArgsConstructor
public class QrController {

    private final QrService qrService;

    @GetMapping("/current")
    public ResponseEntity<Map<String, String>> getCurrent() {
        return ResponseEntity.ok(Map.of("token", qrService.getCurrentToken()));
    }
}
