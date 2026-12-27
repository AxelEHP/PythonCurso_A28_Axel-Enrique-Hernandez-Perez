package com.vehiclerental.exception;

/**
 * Excepcion lanzada cuando el estado actual de una renta o vehiculo impide la transicion solicitada.
 */
public class InvalidRentalStateException extends RuntimeException {

    public InvalidRentalStateException(String message) {
        super(message);
    }
}
