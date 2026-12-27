package com.vehiclerental.dto.vehicle;

import com.vehiclerental.model.enums.VehicleStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/**
 * DTO de entrada para registro y actualizacion de vehiculos.
 */
public record VehicleRequestDto(
        @NotNull(message = "La categoria del vehiculo es obligatoria.")
        Long categoryId,

        @NotBlank(message = "La marca es obligatoria.")
        @Size(max = 60, message = "La marca no puede exceder 60 caracteres.")
        String brand,

        @NotBlank(message = "El modelo es obligatorio.")
        @Size(max = 60, message = "El modelo no puede exceder 60 caracteres.")
        String model,

        @NotNull(message = "El ano del modelo es obligatorio.")
        @Min(value = 1990, message = "El ano del modelo debe ser igual o mayor a 1990.")
        @Max(value = 2100, message = "El ano del modelo no puede superar 2100.")
        Integer modelYear,

        @NotBlank(message = "La placa es obligatoria.")
        @Size(min = 3, max = 20, message = "La placa debe tener entre 3 y 20 caracteres.")
        String licensePlate,

        @NotBlank(message = "El color es obligatorio.")
        @Size(max = 40, message = "El color no puede exceder 40 caracteres.")
        String color,

        @NotBlank(message = "Las caracteristicas del vehiculo son obligatorias.")
        @Size(min = 5, max = 1000, message = "Las caracteristicas deben tener entre 5 y 1000 caracteres.")
        String characteristics,

        @NotNull(message = "La tarifa diaria es obligatoria.")
        @DecimalMin(value = "0.01", message = "La tarifa diaria debe ser mayor a cero.")
        @Digits(integer = 8, fraction = 2, message = "La tarifa diaria debe tener maximo 8 enteros y 2 decimales.")
        BigDecimal dailyRate,

        VehicleStatus status,

        @Size(max = 255, message = "Las observaciones de estado no pueden exceder 255 caracteres.")
        String statusNotes
) {
}
