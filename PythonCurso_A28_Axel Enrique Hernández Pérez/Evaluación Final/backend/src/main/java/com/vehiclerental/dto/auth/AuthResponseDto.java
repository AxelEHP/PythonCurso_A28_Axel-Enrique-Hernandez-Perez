package com.vehiclerental.dto.auth;

/**
 * DTO de respuesta de autenticacion exitosa con token JWT Bearer.
 */
public record AuthResponseDto(
        String token,
        String tokenType,
        long expiresInMs,
        EmployeeProfileDto employee
) {
}
