package com.vehiclerental.dto.rental;

import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.model.enums.VehicleStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO de salida completo para operaciones de renta, devolucion y reportes.
 */
public record RentalResponseDto(
        Long id,
        String rentalCode,
        Long customerId,
        String customerName,
        String customerPhone,
        Long vehicleId,
        String vehicleBrand,
        String vehicleModel,
        Integer vehicleModelYear,
        String vehicleLicensePlate,
        String categoryName,
        Long employeeId,
        String employeeNumber,
        String employeeName,
        Long returnEmployeeId,
        String returnEmployeeName,
        LocalDate startDate,
        LocalDate expectedEndDate,
        LocalDate actualReturnDate,
        BigDecimal dailyRateApplied,
        Integer plannedDays,
        BigDecimal estimatedTotal,
        BigDecimal lateFeeApplied,
        BigDecimal finalTotal,
        VehicleStatus vehicleStatusAtStart,
        String vehicleStatusAtStartLabel,
        VehicleStatus vehicleStatusAtReturn,
        String vehicleStatusAtReturnLabel,
        RentalStatus status,
        String statusLabel,
        boolean overdue,
        long overdueDays,
        String notes,
        LocalDateTime createdAt
) {
}
