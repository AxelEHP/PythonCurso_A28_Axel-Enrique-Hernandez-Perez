package com.vehiclerental.dto.customer;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO de salida con la informacion del cliente.
 */
public record CustomerResponseDto(
        Long id,
        String fullName,
        String address,
        LocalDate birthDate,
        String phone,
        boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
