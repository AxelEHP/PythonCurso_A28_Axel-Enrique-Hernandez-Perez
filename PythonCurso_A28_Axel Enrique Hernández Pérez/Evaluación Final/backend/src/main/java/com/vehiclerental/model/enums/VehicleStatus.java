package com.vehiclerental.model.enums;

/**
 * Estados operativos posibles de un vehiculo dentro de la flota.
 */
public enum VehicleStatus {
    AVAILABLE("Disponible"),
    RENTED("Rentado"),
    MECHANICAL_FAILURE("Falla Mecánica"),
    MAINTENANCE("Mantenimiento");

    private final String displayName;

    VehicleStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /**
     * Indica si el vehiculo puede ser seleccionado para iniciar una renta.
     */
    public boolean isRentable() {
        return this == AVAILABLE;
    }
}
