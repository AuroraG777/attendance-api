package com.cafeteria.attendance.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Genera y rota automáticamente el token QR que se muestra en la pantalla
 * del local. Los empleados escanean este código al marcar entrada/salida.
 *
 * El token rota cada 5 minutos. Se guarda el token anterior para un
 * período de gracia (en caso de que el empleado escaneó justo antes
 * de que rotara).
 *
 * Endpoint público: GET /api/qr/current
 */
@Service
@Slf4j
public class QrService {

    private static final SecureRandom RANDOM    = new SecureRandom();
    private static final String       ALPHABET  = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int          TOKEN_LEN = 16;

    /** Token vigente en este momento. */
    private volatile String currentToken;

    /**
     * Tokens anteriores aún aceptados (período de gracia de 1 rotación).
     * Se acepta el token anterior para evitar rechazar a empleados que
     * escanearon el QR justo antes del cambio.
     */
    private final List<String> recentTokens =
            Collections.synchronizedList(new ArrayList<>());

    public QrService() {
        // Generar el primer token al arrancar
        rotateToken();
    }

    /** Retorna el token QR activo actualmente. */
    public String getCurrentToken() {
        return currentToken;
    }

    /**
     * Valida que el token enviado por el empleado sea el vigente
     * o uno del período de gracia.
     */
    public boolean isValidToken(String token) {
        if (token == null) return false;
        return currentToken.equals(token) || recentTokens.contains(token);
    }

    /**
     * Rota el token cada 60 segundos.
     * El frontend (/qr-display) también refresca cada 60s, así que siempre muestran el mismo token.
     * El período de gracia (1 token anterior) da ~120 segundos totales para que la empleada
     * escanee y envíe el formulario.
     */
    @Scheduled(fixedRate = 60_000)
    public void rotateToken() {
        String newToken = generateToken();

        // Guardar el token actual como "reciente" antes de reemplazarlo
        if (currentToken != null) {
            recentTokens.add(0, currentToken);
            // Mantener como máximo 1 token anterior
            if (recentTokens.size() > 1) {
                recentTokens.remove(recentTokens.size() - 1);
            }
        }

        currentToken = newToken;
        log.debug("QR token rotado. Nuevo token: {}", currentToken);
    }

    private String generateToken() {
        StringBuilder sb = new StringBuilder(TOKEN_LEN);
        for (int i = 0; i < TOKEN_LEN; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }
}
