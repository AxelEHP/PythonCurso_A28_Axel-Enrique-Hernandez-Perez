package com.vehiclerental.dto.report;

import com.vehiclerental.dto.vehicle.VehicleResponseDto;
import java.util.List;

/**
 * DTO de salida para el reporte de disponibilidad general de vehiculos.
 */
public record AvailabilityReportDto(
        long totalVehicles,
        long availableCount,
        long rentedCount,
        long mechanicalFailureCount,
        long maintenanceCount,
        List<CategoryAvailabilityDto> byCategory,
        List<VehicleResponseDto> vehicles
) {
}
