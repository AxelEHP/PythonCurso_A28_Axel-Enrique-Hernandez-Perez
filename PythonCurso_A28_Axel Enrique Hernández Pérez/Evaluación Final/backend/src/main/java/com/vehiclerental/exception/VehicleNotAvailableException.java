package com.vehiclerental.exception;

/**
 * Excepcion lanzada cuando un vehiculo no puede ser rentado por falla mecanica,
 * mantenimiento o renta activa en curso.
 */
public class VehicleNotAvailableException extends RuntimeException {

    public VehicleNotAvailableException(String message) {
        super(message);
    }
}
