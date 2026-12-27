package com.vehiclerental.dto.rental;

import com.vehiclerental.model.enums.VehicleStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * DTO de entrada para procesar la devolucion de un vehiculo y actualizar su disponibilidad.
 */
public record RentalReturnRequestDto(
        @NotNull(message = "La fecha real de devolucion es obligatoria.")
        LocalDate actualReturnDate,

        @NotNull(message = "El estado resultante del vehiculo es obligatorio.")
        VehicleStatus resultingVehicleStatus,

        boolean mechanicalFailureReported,

        @Size(max = 500, message = "Las observaciones de devolucion no pueden exceder 500 caracteres.")
        String notes
) {
}
