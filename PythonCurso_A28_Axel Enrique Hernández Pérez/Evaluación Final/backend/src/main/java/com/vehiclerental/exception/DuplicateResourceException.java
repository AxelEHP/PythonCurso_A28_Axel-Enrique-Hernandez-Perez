package com.vehiclerental.exception;

/**
 * Excepcion lanzada cuando se intenta registrar un identificador unico ya existente (ej. placa).
 */
public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
