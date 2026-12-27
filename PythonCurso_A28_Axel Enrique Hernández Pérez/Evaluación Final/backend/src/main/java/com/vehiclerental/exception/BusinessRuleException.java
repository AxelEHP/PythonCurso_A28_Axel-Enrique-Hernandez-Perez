package com.vehiclerental.exception;

/**
 * Excepcion lanzada ante violaciones de reglas de negocio y validaciones de dominio.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
