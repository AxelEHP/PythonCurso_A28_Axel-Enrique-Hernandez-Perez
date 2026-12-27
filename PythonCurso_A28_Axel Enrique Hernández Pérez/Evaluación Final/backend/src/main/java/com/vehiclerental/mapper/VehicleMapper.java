package com.vehiclerental.mapper;

import com.vehiclerental.dto.vehicle.VehicleResponseDto;
import com.vehiclerental.model.Vehicle;
import org.springframework.stereotype.Component;

/**
 * Mapeador entre la entidad Vehicle y su DTO de salida.
 */
@Component
public class VehicleMapper {

    public VehicleResponseDto toResponseDto(Vehicle vehicle) {
        return new VehicleResponseDto(
                vehicle.getId(),
                vehicle.getCategory().getId(),
                vehicle.getCategory().getCode(),
                vehicle.getCategory().getName(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getModelYear(),
                vehicle.getLicensePlate(),
                vehicle.getColor(),
                vehicle.getCharacteristics(),
                vehicle.getDailyRate(),
                vehicle.getStatus(),
                vehicle.getStatus().getDisplayName(),
                vehicle.getStatusNotes(),
                vehicle.getStatus().isRentable(),
                vehicle.getCreatedAt(),
                vehicle.getUpdatedAt()
        );
    }
}
