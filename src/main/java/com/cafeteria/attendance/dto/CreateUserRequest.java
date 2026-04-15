package com.cafeteria.attendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Request para crear un empleado desde el panel admin.
 *
 * Solo se requiere fullName.
 * username y password son opcionales: si no se proveen, el backend
 * los genera automáticamente (los empleados no hacen login).
 */
public record CreateUserRequest(

    @NotBlank(message = "El nombre completo es obligatorio")
    @Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    String fullName,

    /** Opcional — se auto-genera si es null o vacío. */
    String username,

    /** Opcional — se auto-genera si es null o vacío (empleados no hacen login). */
    String password
) {}
