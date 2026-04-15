package com.cafeteria.attendance.config;

import com.cafeteria.attendance.service.JwtService;
import com.cafeteria.attendance.service.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro JWT: se ejecuta UNA VEZ por cada request HTTP.
 *
 * Flujo por request:
 * ─────────────────
 * 1. ¿Tiene el header "Authorization: Bearer <token>"?
 *    No → dejar pasar (el endpoint puede ser público, ej: /auth/login)
 *
 * 2. Extraer el token del header
 * 3. Extraer el username del token
 * 4. ¿Ya está autenticado en el SecurityContext? No seguir procesando
 *
 * 5. Cargar el usuario desde la BD
 * 6. ¿Es el token válido? → Autenticar en el SecurityContext
 *
 * 7. Continuar con el siguiente filtro en la cadena
 */
@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest  request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain         filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");

        // Si no hay header o no empieza con "Bearer ", dejamos pasar
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extraemos el token (quitamos el prefijo "Bearer ")
        final String jwt      = authHeader.substring(7);
        final String username = jwtService.extractUsername(jwt);

        // Solo procesamos si hay username y el usuario aún no está autenticado
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtService.isTokenValid(jwt, userDetails)) {
                // Construir el objeto de autenticación de Spring Security
                UsernamePasswordAuthenticationToken authToken =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,                          // credentials null (ya autenticado)
                                userDetails.getAuthorities()   // roles del usuario
                        );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Registrar la autenticación en el contexto de la request actual
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
