package com.vehiclerental.mapper;

import com.vehiclerental.dto.category.VehicleCategoryResponseDto;
import com.vehiclerental.model.VehicleCategory;
import org.springframework.stereotype.Component;

/**
 * Mapeador entre la entidad VehicleCategory y su DTO de salida.
 */
@Component
public class VehicleCategoryMapper {

    public VehicleCategoryResponseDto toResponseDto(VehicleCategory category) {
        return new VehicleCategoryResponseDto(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getDescription(),
                category.getFeatures(),
                category.getBaseDailyRate()
        );
    }
}
