package com.vehiclerental.dto.auth;

import com.vehiclerental.model.enums.EmployeeRole;
import java.time.LocalDate;

/**
 * DTO de salida con el perfil publico del empleado autenticado (sin hash de contrasena).
 */
public record EmployeeProfileDto(
        Long id,
        String employeeNumber,
        String fullName,
        LocalDate birthDate,
        String phone,
        String username,
        EmployeeRole role,
        boolean active
) {
}
