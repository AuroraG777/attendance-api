package com.cafeteria.attendance.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.io.Decoders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Servicio que encapsula toda la lógica JWT.
 *
 * ¿Qué es un JWT?
 * ───────────────
 * Es un string con tres partes separadas por puntos:
 *   HEADER.PAYLOAD.SIGNATURE
 *
 * El PAYLOAD contiene los "claims" (datos): username, rol, expiración.
 * La SIGNATURE garantiza que nadie modificó el token (firmado con nuestra clave secreta).
 *
 * Flujo:
 *   1. Login  → generamos JWT y lo enviamos al cliente
 *   2. Request → cliente envía JWT en el header Authorization: Bearer <token>
 *   3. Filtro  → validamos el token y cargamos el usuario
 */
@Service
public class JwtService {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration-ms}")
    private long jwtExpirationMs;

    // ─── Generación ──────────────────────────────────────────────────────

    /**
     * Genera un token JWT para el usuario autenticado.
     * Incluye como claims extra: el rol y el nombre completo.
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> extraClaims = new HashMap<>();

        // Accedemos al rol y nombre si el UserDetails es nuestro User
        if (userDetails instanceof com.cafeteria.attendance.entity.User user) {
            extraClaims.put("role",      user.getRole().name());
            extraClaims.put("full_name", user.getFullName());
            extraClaims.put("user_id",   user.getId().toString());
        }

        return buildToken(extraClaims, userDetails);
    }

    private String buildToken(Map<String, Object> extraClaims, UserDetails userDetails) {
        return Jwts.builder()
                .claims(extraClaims)
                .subject(userDetails.getUsername())
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
                .signWith(getSigningKey())
                .compact();
    }

    // ─── Validación ──────────────────────────────────────────────────────

    /** Valida que el token pertenece al usuario y no ha expirado. */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return username.equals(userDetails.getUsername()) && !isTokenExpired(token);
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    // ─── Extracción de claims ─────────────────────────────────────────────

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Método genérico para extraer cualquier claim del token.
     * Usa una función como parámetro para ser reutilizable.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // ─── Clave de firma ───────────────────────────────────────────────────

    /**
     * Convierte el secret (String) en una SecretKey criptográfica.
     * HMAC-SHA256 requiere mínimo 32 bytes → asegúrate en application.yml.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = jwtSecret.getBytes();
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
