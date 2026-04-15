package com.cafeteria.attendance.exception;

import com.cafeteria.attendance.dto.ApiError;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Manejador global de excepciones.
 *
 * Sin esta clase, Spring devuelve HTML de error genérico que el
 * frontend no puede procesar. Con @RestControllerAdvice interceptamos
 * todas las excepciones y devolvemos nuestro ApiError en JSON.
 *
 * Cada @ExceptionHandler captura un tipo de excepción específico.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Credenciales incorrectas (usuario o contraseña).
     * Spring Security lanza BadCredentialsException en el AuthenticationManager.
     */
    @ExceptionHandler({BadCredentialsException.class, UsernameNotFoundException.class})
    public ResponseEntity<ApiError> handleBadCredentials(
            RuntimeException ex,
            HttpServletRequest request) {

        // IMPORTANTE: no decimos "contraseña incorrecta" ni "usuario no existe"
        // por seguridad → mensaje genérico
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ApiError(
                    401,
                    "No autorizado",
                    "Credenciales inválidas",
                    request.getRequestURI()
                ));
    }

    /**
     * Usuario desactivado.
     * Ocurre cuando active=false en la tabla users.
     */
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ApiError> handleDisabledUser(
            DisabledException ex,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ApiError(
                    403,
                    "Cuenta desactivada",
                    "Tu cuenta ha sido desactivada. Contacta al administrador.",
                    request.getRequestURI()
                ));
    }

    /**
     * Errores de validación de DTOs (campos @NotBlank, @Size, etc.).
     * Devuelve la lista de todos los campos inválidos.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(
            MethodArgumentNotValidException ex,
            HttpServletRequest request) {

        List<String> details = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .toList();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ApiError(
                    400,
                    "Validación fallida",
                    "Hay campos con errores",
                    request.getRequestURI(),
                    details
                ));
    }

    /**
     * Errores de negocio lanzados explícitamente desde los servicios.
     * Ejemplo: "Ya marcaste entrada hoy", "Estás fuera del rango permitido".
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiError> handleBusinessError(
            IllegalStateException ex,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ApiError(
                    409,
                    "Error de negocio",
                    ex.getMessage(),
                    request.getRequestURI()
                ));
    }

    /**
     * Cualquier otro error no manejado → 500 genérico.
     * El mensaje interno NO se expone al cliente por seguridad.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGenericError(
            Exception ex,
            HttpServletRequest request) {

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ApiError(
                    500,
                    "Error interno",
                    "Ocurrió un error inesperado. Intenta de nuevo.",
                    request.getRequestURI()
                ));
    }
}
