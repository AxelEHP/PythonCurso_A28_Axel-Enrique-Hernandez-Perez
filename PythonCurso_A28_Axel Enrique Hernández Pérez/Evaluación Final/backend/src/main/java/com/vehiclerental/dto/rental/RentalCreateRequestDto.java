package com.vehiclerental.dto.rental;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * DTO de entrada para registrar una nueva renta de vehiculo.
 */
public record RentalCreateRequestDto(
        @NotNull(message = "El identificador del cliente es obligatorio.")
        Long customerId,

        @NotNull(message = "El identificador del vehiculo es obligatorio.")
        Long vehicleId,

        @NotNull(message = "La fecha de inicio de la renta es obligatoria.")
        LocalDate startDate,

        @NotNull(message = "La fecha esperada de devolucion es obligatoria.")
        LocalDate expectedEndDate,

        @Size(max = 500, message = "Las observaciones no pueden exceder 500 caracteres.")
        String notes
) {
}
