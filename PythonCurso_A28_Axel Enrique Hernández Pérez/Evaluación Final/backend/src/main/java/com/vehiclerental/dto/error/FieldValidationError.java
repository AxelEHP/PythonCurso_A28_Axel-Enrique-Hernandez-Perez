package com.vehiclerental.dto.error;

/**
 * Representa un error puntual de validacion sobre un campo de entrada.
 */
public record FieldValidationError(
        String field,
        String message
) {
}
