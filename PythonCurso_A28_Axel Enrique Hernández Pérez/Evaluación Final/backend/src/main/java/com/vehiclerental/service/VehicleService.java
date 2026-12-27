package com.vehiclerental.service;

import com.vehiclerental.dto.vehicle.VehicleRequestDto;
import com.vehiclerental.dto.vehicle.VehicleResponseDto;
import com.vehiclerental.dto.vehicle.VehicleStatusUpdateDto;
import com.vehiclerental.exception.BusinessRuleException;
import com.vehiclerental.exception.DuplicateResourceException;
import com.vehiclerental.exception.InvalidRentalStateException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.exception.VehicleNotAvailableException;
import com.vehiclerental.mapper.VehicleMapper;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleCategory;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.model.enums.VehicleStatus;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.VehicleRepository;
import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de negocio para la gestion de flota y validacion estricta de disponibilidad.
 */
@Service
public class VehicleService {

    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryService categoryService;
    private final RentalRepository rentalRepository;
    private final VehicleMapper vehicleMapper;

    public VehicleService(
            VehicleRepository vehicleRepository,
            VehicleCategoryService categoryService,
            RentalRepository rentalRepository,
            VehicleMapper vehicleMapper
    ) {
        this.vehicleRepository = vehicleRepository;
        this.categoryService = categoryService;
        this.rentalRepository = rentalRepository;
        this.vehicleMapper = vehicleMapper;
    }

    @Transactional(readOnly = true)
    public List<VehicleResponseDto> listFiltered(VehicleStatus status, Long categoryId) {
        Specification<Vehicle> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Sort sort = Sort.by(Sort.Direction.ASC, "brand", "model", "id");
        return vehicleRepository.findAll(spec, sort)
                .stream()
                .map(vehicleMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<VehicleResponseDto> listAvailableForRental() {
        return vehicleRepository.findByStatusOrderByBrandAscModelAsc(VehicleStatus.AVAILABLE)
                .stream()
                .filter(v -> !rentalRepository.existsByVehicleIdAndStatus(v.getId(), RentalStatus.ACTIVE))
                .map(vehicleMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public VehicleResponseDto getById(Long id) {
        return vehicleMapper.toResponseDto(findVehicleWithCategoryOrThrow(id));
    }

    @Transactional
    public VehicleResponseDto create(VehicleRequestDto request) {
        String normalizedPlate = normalizePlate(request.licensePlate());
        if (vehicleRepository.existsByLicensePlateIgnoreCase(normalizedPlate)) {
            throw new DuplicateResourceException("Ya existe un vehiculo registrado con la placa: " + normalizedPlate);
        }

        VehicleCategory category = categoryService.getEntityById(request.categoryId());
        VehicleStatus initialStatus = request.status() != null ? request.status() : VehicleStatus.AVAILABLE;
        if (initialStatus == VehicleStatus.RENTED) {
            throw new BusinessRuleException("No se puede registrar un vehiculo nuevo directamente en estado RENTED.");
        }
        String normalizedNotes = validateStatusNotes(initialStatus, request.statusNotes());

        Vehicle vehicle = Vehicle.builder()
                .category(category)
                .brand(request.brand().trim())
                .model(request.model().trim())
                .modelYear(request.modelYear())
                .licensePlate(normalizedPlate)
                .color(request.color().trim())
                .characteristics(request.characteristics().trim())
                .dailyRate(request.dailyRate())
                .status(initialStatus)
                .statusNotes(normalizedNotes)
                .build();

        Vehicle saved = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponseDto(saved);
    }

    @Transactional
    public VehicleResponseDto update(Long id, VehicleRequestDto request) {
        Vehicle existing = findVehicleWithCategoryOrThrow(id);
        String normalizedPlate = normalizePlate(request.licensePlate());
        if (vehicleRepository.existsByLicensePlateIgnoreCaseAndIdNot(normalizedPlate, id)) {
            throw new DuplicateResourceException("Ya existe otro vehiculo con la placa: " + normalizedPlate);
        }

        VehicleCategory category = categoryService.getEntityById(request.categoryId());

        if (request.status() != null && request.status() != existing.getStatus()) {
            validateManualStatusTransition(existing, request.status());
            existing.setStatus(request.status());
            existing.setStatusNotes(validateStatusNotes(request.status(), request.statusNotes()));
        } else if (request.statusNotes() != null) {
            existing.setStatusNotes(validateStatusNotes(existing.getStatus(), request.statusNotes()));
        }

        existing.setCategory(category);
        existing.setBrand(request.brand().trim());
        existing.setModel(request.model().trim());
        existing.setModelYear(request.modelYear());
        existing.setLicensePlate(normalizedPlate);
        existing.setColor(request.color().trim());
        existing.setCharacteristics(request.characteristics().trim());
        existing.setDailyRate(request.dailyRate());

        Vehicle updated = vehicleRepository.save(existing);
        return vehicleMapper.toResponseDto(updated);
    }

    @Transactional
    public VehicleResponseDto updateStatus(Long id, VehicleStatusUpdateDto request) {
        Vehicle vehicle = findVehicleWithCategoryOrThrow(id);
        validateManualStatusTransition(vehicle, request.status());

        String normalizedNotes = validateStatusNotes(request.status(), request.statusNotes());
        vehicle.setStatus(request.status());
        vehicle.setStatusNotes(normalizedNotes);

        Vehicle saved = vehicleRepository.save(vehicle);
        return vehicleMapper.toResponseDto(saved);
    }

    @Transactional
    public void delete(Long id) {
        Vehicle vehicle = findVehicleWithCategoryOrThrow(id);
        if (vehicle.getStatus() == VehicleStatus.RENTED
                || rentalRepository.existsByVehicleIdAndStatus(id, RentalStatus.ACTIVE)) {
            throw new InvalidRentalStateException(
                    "No se puede eliminar un vehiculo con una renta activa en curso."
            );
        }
        if (rentalRepository.existsByVehicleId(id)) {
            throw new BusinessRuleException(
                    "No se puede eliminar un vehiculo con historial de rentas; cambie su estado a Mantenimiento."
            );
        }
        vehicleRepository.delete(vehicle);
    }

    /**
     * Regla critica de negocio: un vehiculo solo puede rentarse si su estado es AVAILABLE
     * y no tiene ninguna renta ACTIVE registrada.
     */
    @Transactional(readOnly = true)
    public Vehicle validateAvailabilityForRental(Long vehicleId) {
        if (vehicleId == null) {
            throw new BusinessRuleException("El identificador del vehiculo es obligatorio.");
        }

        Vehicle vehicle = findVehicleWithCategoryOrThrow(vehicleId);

        if (vehicle.getStatus() == VehicleStatus.MECHANICAL_FAILURE
                || vehicle.getStatus() == VehicleStatus.MAINTENANCE) {
            throw new VehicleNotAvailableException(
                    "El vehiculo con placa " + vehicle.getLicensePlate()
                            + " no puede rentarse porque presenta estado: "
                            + vehicle.getStatus().getDisplayName() + "."
            );
        }

        boolean hasActiveRental = rentalRepository.existsByVehicleIdAndStatus(vehicle.getId(), RentalStatus.ACTIVE);
        if (vehicle.getStatus() == VehicleStatus.RENTED || hasActiveRental) {
            throw new VehicleNotAvailableException(
                    "El vehiculo con placa " + vehicle.getLicensePlate()
                            + " ya cuenta con una renta activa y no puede rentarse nuevamente."
            );
        }

        if (!vehicle.getStatus().isRentable()) {
            throw new VehicleNotAvailableException(
                    "El vehiculo no se encuentra disponible para renta. Estado actual: "
                            + vehicle.getStatus().getDisplayName()
            );
        }

        return vehicle;
    }

    private Vehicle findVehicleWithCategoryOrThrow(Long id) {
        return vehicleRepository.findWithCategoryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vehiculo no encontrado con id: " + id));
    }

    private void validateManualStatusTransition(Vehicle vehicle, VehicleStatus targetStatus) {
        if (targetStatus == VehicleStatus.RENTED) {
            throw new BusinessRuleException(
                    "El estado RENTED solo puede asignarse automaticamente al registrar una renta."
            );
        }
        if (vehicle.getStatus() == VehicleStatus.RENTED
                || rentalRepository.existsByVehicleIdAndStatus(vehicle.getId(), RentalStatus.ACTIVE)) {
            throw new InvalidRentalStateException(
                    "El vehiculo tiene una renta activa; debe procesar su devolucion antes de cambiar el estado."
            );
        }
    }

    private String validateStatusNotes(VehicleStatus status, String rawNotes) {
        String trimmed = rawNotes != null ? rawNotes.trim() : "";
        if (status == VehicleStatus.MECHANICAL_FAILURE || status == VehicleStatus.MAINTENANCE) {
            if (trimmed.isEmpty()) {
                throw new BusinessRuleException(
                        "Debe proporcionar observaciones al asignar estado " + status.getDisplayName() + "."
                );
            }
            return trimmed;
        }
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String normalizePlate(String licensePlate) {
        return licensePlate.trim().toUpperCase();
    }
}
