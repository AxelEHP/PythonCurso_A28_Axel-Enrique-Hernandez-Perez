package com.vehiclerental.dto.vehicle;

import com.vehiclerental.model.enums.VehicleStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO de salida para representar un vehiculo y su disponibilidad operativa actual.
 */
public record VehicleResponseDto(
        Long id,
        Long categoryId,
        String categoryCode,
        String categoryName,
        String brand,
        String model,
        Integer modelYear,
        String licensePlate,
        String color,
        String characteristics,
        BigDecimal dailyRate,
        VehicleStatus status,
        String statusLabel,
        String statusNotes,
        boolean rentable,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
