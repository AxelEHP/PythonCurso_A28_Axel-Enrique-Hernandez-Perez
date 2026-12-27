package com.vehiclerental.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * DTO de entrada para creacion y actualizacion de clientes.
 */
public record CustomerRequestDto(
        @NotBlank(message = "El nombre completo del cliente es obligatorio.")
        @Size(min = 3, max = 150, message = "El nombre completo debe tener entre 3 y 150 caracteres.")
        String fullName,

        @NotBlank(message = "La direccion es obligatoria.")
        @Size(min = 5, max = 255, message = "La direccion debe tener entre 5 y 255 caracteres.")
        String address,

        @NotNull(message = "La fecha de nacimiento es obligatoria.")
        @Past(message = "La fecha de nacimiento debe ser anterior a la fecha actual.")
        LocalDate birthDate,

        @NotBlank(message = "El numero telefonico es obligatorio.")
        @Pattern(regexp = "^[0-9+\\-\\s()]{7,20}$", message = "El telefono debe tener entre 7 y 20 caracteres validos.")
        String phone,

        Boolean active
) {
}
