package com.vehiclerental.service;

import com.vehiclerental.dto.category.VehicleCategoryResponseDto;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.mapper.VehicleCategoryMapper;
import com.vehiclerental.model.VehicleCategory;
import com.vehiclerental.repository.VehicleCategoryRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de consulta para las categorias de vehiculos (Economico, Sedan, SUV).
 */
@Service
public class VehicleCategoryService {

    private final VehicleCategoryRepository categoryRepository;
    private final VehicleCategoryMapper categoryMapper;

    public VehicleCategoryService(
            VehicleCategoryRepository categoryRepository,
            VehicleCategoryMapper categoryMapper
    ) {
        this.categoryRepository = categoryRepository;
        this.categoryMapper = categoryMapper;
    }

    @Transactional(readOnly = true)
    public List<VehicleCategoryResponseDto> listAll() {
        return categoryRepository.findAllByOrderByBaseDailyRateAsc()
                .stream()
                .map(categoryMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public VehicleCategoryResponseDto getById(Long id) {
        return categoryMapper.toResponseDto(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public VehicleCategory getEntityById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria de vehiculo no encontrada con id: " + id));
    }
}
