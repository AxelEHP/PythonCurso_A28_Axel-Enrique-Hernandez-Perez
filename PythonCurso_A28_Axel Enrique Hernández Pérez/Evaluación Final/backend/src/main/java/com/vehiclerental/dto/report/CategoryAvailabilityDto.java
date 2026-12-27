package com.vehiclerental.dto.report;

import java.math.BigDecimal;

/**
 * Resumen de disponibilidad de flota agrupado por categoria de vehiculo.
 */
public record CategoryAvailabilityDto(
        Long categoryId,
        String categoryCode,
        String categoryName,
        BigDecimal baseDailyRate,
        long totalVehicles,
        long availableCount,
        long rentedCount,
        long mechanicalFailureCount,
        long maintenanceCount
) {
}
