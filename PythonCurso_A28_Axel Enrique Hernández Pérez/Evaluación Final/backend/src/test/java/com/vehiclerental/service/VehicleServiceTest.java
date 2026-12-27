package com.vehiclerental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VehicleServiceTest {

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private VehicleCategoryService categoryService;

    @Mock
    private RentalRepository rentalRepository;

    private VehicleService vehicleService;

    private VehicleCategory sedanCategory;

    @BeforeEach
    void setUp() {
        vehicleService = new VehicleService(
                vehicleRepository,
                categoryService,
                rentalRepository,
                new VehicleMapper()
        );
        sedanCategory = VehicleCategory.builder()
                .id(2L)
                .code("SEDAN")
                .name("Sedán")
                .description("Sedán ejecutivo")
                .features("5 pasajeros, A/C")
                .baseDailyRate(new BigDecimal("950.00"))
                .build();
    }

    @Test
    void validateAvailabilityForRental_shouldReturnVehicle_whenAvailableAndNoActiveRental() {
        Vehicle vehicle = buildVehicle(1L, "ABC-101-A", VehicleStatus.AVAILABLE);
        when(vehicleRepository.findWithCategoryById(1L)).thenReturn(Optional.of(vehicle));
        when(rentalRepository.existsByVehicleIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(false);

        Vehicle result = vehicleService.validateAvailabilityForRental(1L);

        assertSame(vehicle, result);
    }

    @Test
    void validateAvailabilityForRental_shouldThrowVehicleNotAvailable_whenMechanicalFailure() {
        Vehicle vehicle = buildVehicle(6L, "GHI-302-F", VehicleStatus.MECHANICAL_FAILURE);
        when(vehicleRepository.findWithCategoryById(6L)).thenReturn(Optional.of(vehicle));

        assertThrows(VehicleNotAvailableException.class, () -> vehicleService.validateAvailabilityForRental(6L));
    }

    @Test
    void validateAvailabilityForRental_shouldThrowVehicleNotAvailable_whenMaintenance() {
        Vehicle vehicle = buildVehicle(7L, "ABC-103-G", VehicleStatus.MAINTENANCE);
        when(vehicleRepository.findWithCategoryById(7L)).thenReturn(Optional.of(vehicle));

        assertThrows(VehicleNotAvailableException.class, () -> vehicleService.validateAvailabilityForRental(7L));
    }

    @Test
    void validateAvailabilityForRental_shouldThrowVehicleNotAvailable_whenRented() {
        Vehicle vehicle = buildVehicle(4L, "DEF-202-D", VehicleStatus.RENTED);
        when(vehicleRepository.findWithCategoryById(4L)).thenReturn(Optional.of(vehicle));
        when(rentalRepository.existsByVehicleIdAndStatus(4L, RentalStatus.ACTIVE)).thenReturn(true);

        assertThrows(VehicleNotAvailableException.class, () -> vehicleService.validateAvailabilityForRental(4L));
    }

    @Test
    void validateAvailabilityForRental_shouldThrowVehicleNotAvailable_whenStatusAvailableButActiveRentalExists() {
        Vehicle vehicle = buildVehicle(10L, "XYZ-999-Z", VehicleStatus.AVAILABLE);
        when(vehicleRepository.findWithCategoryById(10L)).thenReturn(Optional.of(vehicle));
        when(rentalRepository.existsByVehicleIdAndStatus(10L, RentalStatus.ACTIVE)).thenReturn(true);

        assertThrows(VehicleNotAvailableException.class, () -> vehicleService.validateAvailabilityForRental(10L));
    }

    @Test
    void validateAvailabilityForRental_shouldThrowResourceNotFound_whenVehicleMissing() {
        when(vehicleRepository.findWithCategoryById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> vehicleService.validateAvailabilityForRental(999L));
    }

    @Test
    void create_shouldThrowDuplicateResource_whenLicensePlateExists() {
        VehicleRequestDto request = new VehicleRequestDto(
                2L, "Toyota", "Corolla", 2024, "DEF-201-C",
                "Azul", "Automatico 5 pasajeros", new BigDecimal("950.00"),
                VehicleStatus.AVAILABLE, null
        );
        when(vehicleRepository.existsByLicensePlateIgnoreCase("DEF-201-C")).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> vehicleService.create(request));
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void create_shouldThrowBusinessRule_whenInitialStatusIsRented() {
        VehicleRequestDto request = new VehicleRequestDto(
                2L, "Toyota", "Corolla", 2024, "NEW-123-A",
                "Azul", "Automatico 5 pasajeros", new BigDecimal("950.00"),
                VehicleStatus.RENTED, null
        );
        when(vehicleRepository.existsByLicensePlateIgnoreCase("NEW-123-A")).thenReturn(false);
        when(categoryService.getEntityById(2L)).thenReturn(sedanCategory);

        assertThrows(BusinessRuleException.class, () -> vehicleService.create(request));
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void updateStatus_shouldThrowInvalidRentalState_whenVehicleHasActiveRental() {
        Vehicle vehicle = buildVehicle(4L, "DEF-202-D", VehicleStatus.RENTED);
        when(vehicleRepository.findWithCategoryById(4L)).thenReturn(Optional.of(vehicle));

        VehicleStatusUpdateDto request = new VehicleStatusUpdateDto(VehicleStatus.AVAILABLE, null);

        assertThrows(InvalidRentalStateException.class, () -> vehicleService.updateStatus(4L, request));
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void updateStatus_shouldThrowBusinessRule_whenMechanicalFailureWithoutNotes() {
        Vehicle vehicle = buildVehicle(1L, "ABC-101-A", VehicleStatus.AVAILABLE);
        when(vehicleRepository.findWithCategoryById(1L)).thenReturn(Optional.of(vehicle));
        when(rentalRepository.existsByVehicleIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(false);

        VehicleStatusUpdateDto request = new VehicleStatusUpdateDto(VehicleStatus.MECHANICAL_FAILURE, "   ");

        assertThrows(BusinessRuleException.class, () -> vehicleService.updateStatus(1L, request));
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void updateStatus_shouldReleaseVehicleToAvailable_whenRepairCompleted() {
        Vehicle vehicle = buildVehicle(6L, "GHI-302-F", VehicleStatus.MECHANICAL_FAILURE);
        vehicle.setStatusNotes("Frenos en reparacion");
        when(vehicleRepository.findWithCategoryById(6L)).thenReturn(Optional.of(vehicle));
        when(rentalRepository.existsByVehicleIdAndStatus(6L, RentalStatus.ACTIVE)).thenReturn(false);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));

        VehicleResponseDto updated = vehicleService.updateStatus(
                6L,
                new VehicleStatusUpdateDto(VehicleStatus.AVAILABLE, null)
        );

        assertEquals(VehicleStatus.AVAILABLE, updated.status());
        assertNull(updated.statusNotes());
    }

    private Vehicle buildVehicle(Long id, String plate, VehicleStatus status) {
        return Vehicle.builder()
                .id(id)
                .category(sedanCategory)
                .brand("Toyota")
                .model("Corolla")
                .modelYear(2024)
                .licensePlate(plate)
                .color("Azul")
                .characteristics("Motor 2.0L, 5 pasajeros")
                .dailyRate(new BigDecimal("950.00"))
                .status(status)
                .build();
    }
}
