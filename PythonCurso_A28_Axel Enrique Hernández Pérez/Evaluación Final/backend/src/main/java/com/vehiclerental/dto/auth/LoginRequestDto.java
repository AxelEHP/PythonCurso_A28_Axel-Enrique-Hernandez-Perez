package com.vehiclerental.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para autenticacion de empleados (acepta username o numero de empleado).
 */
public record LoginRequestDto(
        @NotBlank(message = "El usuario o numero de empleado es obligatorio.")
        @Size(max = 50, message = "El identificador no puede exceder 50 caracteres.")
        String username,

        @NotBlank(message = "La contrasena es obligatoria.")
        @Size(min = 4, max = 100, message = "La contrasena debe tener entre 4 y 100 caracteres.")
        String password
) {
}
