package com.vehiclerental.model.enums;

/**
 * Estados posibles del ciclo de vida de una renta.
 */
public enum RentalStatus {
    ACTIVE("Activa"),
    RETURNED("Devuelta");

    private final String displayName;

    RentalStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
