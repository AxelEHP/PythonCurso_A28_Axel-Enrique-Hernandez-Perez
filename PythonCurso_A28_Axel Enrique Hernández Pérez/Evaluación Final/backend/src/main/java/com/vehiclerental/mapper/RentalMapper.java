package com.vehiclerental.mapper;

import com.vehiclerental.dto.rental.RentalResponseDto;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.enums.RentalStatus;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import org.springframework.stereotype.Component;

/**
 * Mapeador entre la entidad Rental y su DTO completo de salida.
 */
@Component
public class RentalMapper {

    public RentalResponseDto toResponseDto(Rental rental) {
        LocalDate referenceDate = rental.getStatus() == RentalStatus.RETURNED && rental.getActualReturnDate() != null
                ? rental.getActualReturnDate()
                : LocalDate.now();
        long overdueDays = referenceDate.isAfter(rental.getExpectedEndDate())
                ? ChronoUnit.DAYS.between(rental.getExpectedEndDate(), referenceDate)
                : 0L;

        return new RentalResponseDto(
                rental.getId(),
                rental.getRentalCode(),
                rental.getCustomer().getId(),
                rental.getCustomer().getFullName(),
                rental.getCustomer().getPhone(),
                rental.getVehicle().getId(),
                rental.getVehicle().getBrand(),
                rental.getVehicle().getModel(),
                rental.getVehicle().getModelYear(),
                rental.getVehicle().getLicensePlate(),
                rental.getVehicle().getCategory().getName(),
                rental.getEmployee().getId(),
                rental.getEmployee().getEmployeeNumber(),
                rental.getEmployee().getFullName(),
                rental.getReturnEmployee() != null ? rental.getReturnEmployee().getId() : null,
                rental.getReturnEmployee() != null ? rental.getReturnEmployee().getFullName() : null,
                rental.getStartDate(),
                rental.getExpectedEndDate(),
                rental.getActualReturnDate(),
                rental.getDailyRateApplied(),
                rental.getPlannedDays(),
                rental.getEstimatedTotal(),
                rental.getLateFeeApplied(),
                rental.getFinalTotal(),
                rental.getVehicleStatusAtStart(),
                rental.getVehicleStatusAtStart().getDisplayName(),
                rental.getVehicleStatusAtReturn(),
                rental.getVehicleStatusAtReturn() != null ? rental.getVehicleStatusAtReturn().getDisplayName() : null,
                rental.getStatus(),
                rental.getStatus().getDisplayName(),
                overdueDays > 0,
                overdueDays,
                rental.getNotes(),
                rental.getCreatedAt()
        );
    }
}
