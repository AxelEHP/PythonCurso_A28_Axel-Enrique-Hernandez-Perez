package com.vehiclerental.dto.vehicle;

import com.vehiclerental.model.enums.VehicleStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * DTO de entrada para actualizar exclusivamente el estado operativo de un vehiculo.
 */
public record VehicleStatusUpdateDto(
        @NotNull(message = "El nuevo estado del vehiculo es obligatorio.")
        VehicleStatus status,

        @Size(max = 255, message = "Las observaciones de estado no pueden exceder 255 caracteres.")
        String statusNotes
) {
}
