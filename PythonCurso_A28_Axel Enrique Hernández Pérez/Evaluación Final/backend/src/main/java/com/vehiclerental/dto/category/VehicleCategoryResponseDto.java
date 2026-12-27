package com.vehiclerental.dto.category;

import java.math.BigDecimal;

/**
 * DTO de salida para las categorias de vehiculos (Economico, Sedan, SUV).
 */
public record VehicleCategoryResponseDto(
        Long id,
        String code,
        String name,
        String description,
        String features,
        BigDecimal baseDailyRate
) {
}
