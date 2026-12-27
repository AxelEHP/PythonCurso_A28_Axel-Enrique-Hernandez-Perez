package com.vehiclerental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vehiclerental.config.AppRentalProperties;
import com.vehiclerental.dto.rental.RentalCreateRequestDto;
import com.vehiclerental.dto.rental.RentalResponseDto;
import com.vehiclerental.dto.rental.RentalReturnRequestDto;
import com.vehiclerental.exception.BusinessRuleException;
import com.vehiclerental.exception.InvalidRentalStateException;
import com.vehiclerental.exception.VehicleNotAvailableException;
import com.vehiclerental.mapper.RentalMapper;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Employee;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleCategory;
import com.vehiclerental.model.enums.EmployeeRole;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.model.enums.VehicleStatus;
import com.vehiclerental.repository.EmployeeRepository;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.VehicleRepository;
import com.vehiclerental.strategy.LateReturnTariffStrategy;
import com.vehiclerental.strategy.StandardTariffStrategy;
import com.vehiclerental.strategy.TariffCalculatorService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private VehicleService vehicleService;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    private RentalService rentalService;

    private Employee employee;
    private Customer customer;
    private VehicleCategory suvCategory;

    @BeforeEach
    void setUp() {
        AppRentalProperties properties = new AppRentalProperties();
        properties.getRental().setMinDays(1);
        properties.getRental().setLateFeeMultiplier(new BigDecimal("1.5"));

        TariffCalculatorService tariffCalculatorService = new TariffCalculatorService(
                List.of(new StandardTariffStrategy(properties), new LateReturnTariffStrategy(properties)),
                properties
        );

        rentalService = new RentalService(
                rentalRepository,
                customerService,
                vehicleService,
                vehicleRepository,
                employeeRepository,
                tariffCalculatorService,
                new RentalMapper()
        );

        employee = Employee.builder()
                .id(1L)
                .employeeNumber("EMP-001")
                .fullName("Carlos Mendoza Rivera")
                .birthDate(LocalDate.of(1992, 4, 15))
                .phone("5551234501")
                .username("carlos.mendoza")
                .passwordHash("$2a$10$hash")
                .role(EmployeeRole.EMPLOYEE)
                .active(true)
                .build();

        customer = Customer.builder()
                .id(1L)
                .fullName("Mariana Guadalupe Lopez Ortiz")
                .address("Av. Reforma 245, CDMX")
                .birthDate(LocalDate.of(1991, 3, 12))
                .phone("5541122334")
                .active(true)
                .build();

        suvCategory = VehicleCategory.builder()
                .id(3L)
                .code("SUV")
                .name("SUV")
                .description("Camioneta utilitaria")
                .features("5 pasajeros")
                .baseDailyRate(new BigDecimal("1450.00"))
                .build();
    }

    @Test
    void createRental_shouldPersistActiveRentalAndMarkVehicleRented_whenVehicleIsAvailable() {
        Vehicle availableVehicle = buildVehicle(5L, "GHI-301-E", new BigDecimal("1450.00"), VehicleStatus.AVAILABLE);
        RentalCreateRequestDto request = new RentalCreateRequestDto(
                1L, 5L, LocalDate.of(2026, 12, 27), LocalDate.of(2026, 12, 30), "Entrega con tanque lleno"
        );

        when(employeeRepository.findByUsernameIgnoreCaseAndActiveTrue("carlos.mendoza"))
                .thenReturn(Optional.of(employee));
        when(customerService.getActiveCustomerEntity(1L)).thenReturn(customer);
        when(vehicleService.validateAvailabilityForRental(5L)).thenReturn(availableVehicle);
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> {
            Rental r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        RentalResponseDto response = rentalService.createRental(request, "carlos.mendoza");

        assertNotNull(response.rentalCode());
        assertEquals(RentalStatus.ACTIVE, response.status());
        assertEquals(VehicleStatus.AVAILABLE, response.vehicleStatusAtStart());
        assertEquals(VehicleStatus.RENTED, availableVehicle.getStatus());
        assertEquals(3, response.plannedDays());
        assertEquals(new BigDecimal("4350.00"), response.estimatedTotal());
        verify(vehicleRepository).save(availableVehicle);
        verify(rentalRepository).save(any(Rental.class));
    }

    @Test
    void createRental_shouldRejectRental_whenVehicleHasMechanicalFailure() {
        RentalCreateRequestDto request = new RentalCreateRequestDto(
                1L, 6L, LocalDate.of(2026, 12, 27), LocalDate.of(2026, 12, 29), null
        );
        when(employeeRepository.findByUsernameIgnoreCaseAndActiveTrue("carlos.mendoza"))
                .thenReturn(Optional.of(employee));
        when(customerService.getActiveCustomerEntity(1L)).thenReturn(customer);
        when(vehicleService.validateAvailabilityForRental(6L))
                .thenThrow(new VehicleNotAvailableException("Vehiculo con falla mecanica"));

        assertThrows(VehicleNotAvailableException.class, () -> rentalService.createRental(request, "carlos.mendoza"));
        verify(rentalRepository, never()).save(any());
        verify(vehicleRepository, never()).save(any());
    }

    @Test
    void createRental_shouldRejectRental_whenCustomerIsInactive() {
        RentalCreateRequestDto request = new RentalCreateRequestDto(
                99L, 5L, LocalDate.of(2026, 12, 27), LocalDate.of(2026, 12, 29), null
        );
        when(employeeRepository.findByUsernameIgnoreCaseAndActiveTrue("carlos.mendoza"))
                .thenReturn(Optional.of(employee));
        when(customerService.getActiveCustomerEntity(99L))
                .thenThrow(new BusinessRuleException("El cliente se encuentra inactivo"));

        assertThrows(BusinessRuleException.class, () -> rentalService.createRental(request, "carlos.mendoza"));
        verify(rentalRepository, never()).save(any());
    }

    @Test
    void returnRental_shouldReleaseVehicleToAvailableAndCalculateStandardTotal_whenNoFailureAndOnTime() {
        Vehicle rentedVehicle = buildVehicle(5L, "GHI-301-E", new BigDecimal("1450.00"), VehicleStatus.RENTED);
        Rental activeRental = buildActiveRental(10L, rentedVehicle, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 23));

        RentalReturnRequestDto returnRequest = new RentalReturnRequestDto(
                LocalDate.of(2026, 12, 23),
                VehicleStatus.AVAILABLE,
                false,
                "Devuelto limpio y sin danos"
        );

        when(rentalRepository.findDetailById(10L)).thenReturn(Optional.of(activeRental));
        when(employeeRepository.findByUsernameIgnoreCaseAndActiveTrue("carlos.mendoza"))
                .thenReturn(Optional.of(employee));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalResponseDto response = rentalService.returnRental(10L, returnRequest, "carlos.mendoza");

        assertEquals(RentalStatus.RETURNED, response.status());
        assertEquals(VehicleStatus.AVAILABLE, response.vehicleStatusAtReturn());
        assertEquals(VehicleStatus.AVAILABLE, rentedVehicle.getStatus());
        assertNull(rentedVehicle.getStatusNotes());
        assertEquals(new BigDecimal("0.00"), response.lateFeeApplied());
        assertEquals(new BigDecimal("4350.00"), response.finalTotal());
    }

    @Test
    void returnRental_shouldApplyLateFee_whenReturnedAfterExpectedEndDate() {
        Vehicle rentedVehicle = buildVehicle(5L, "GHI-301-E", new BigDecimal("1450.00"), VehicleStatus.RENTED);
        Rental activeRental = buildActiveRental(11L, rentedVehicle, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));

        RentalReturnRequestDto returnRequest = new RentalReturnRequestDto(
                LocalDate.of(2026, 12, 23),
                VehicleStatus.AVAILABLE,
                false,
                "1 dia de retraso"
        );

        when(rentalRepository.findDetailById(11L)).thenReturn(Optional.of(activeRental));
        when(employeeRepository.findByUsernameIgnoreCaseAndActiveTrue("carlos.mendoza"))
                .thenReturn(Optional.of(employee));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalResponseDto response = rentalService.returnRental(11L, returnRequest, "carlos.mendoza");

        assertEquals(RentalStatus.RETURNED, response.status());
        assertEquals(new BigDecimal("2175.00"), response.lateFeeApplied());
        assertEquals(new BigDecimal("5075.00"), response.finalTotal());
        assertTrue(response.overdue());
        assertEquals(1L, response.overdueDays());
    }

    @Test
    void returnRental_shouldBlockVehicleInMechanicalFailure_whenFailureReportedEvenIfStatusSentAsAvailable() {
        Vehicle rentedVehicle = buildVehicle(5L, "GHI-301-E", new BigDecimal("1450.00"), VehicleStatus.RENTED);
        Rental activeRental = buildActiveRental(12L, rentedVehicle, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));

        RentalReturnRequestDto returnRequest = new RentalReturnRequestDto(
                LocalDate.of(2026, 12, 22),
                VehicleStatus.AVAILABLE,
                true,
                "Falla detectada en transmision automatica"
        );

        when(rentalRepository.findDetailById(12L)).thenReturn(Optional.of(activeRental));
        when(employeeRepository.findByUsernameIgnoreCaseAndActiveTrue("carlos.mendoza"))
                .thenReturn(Optional.of(employee));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalResponseDto response = rentalService.returnRental(12L, returnRequest, "carlos.mendoza");

        assertEquals(VehicleStatus.MECHANICAL_FAILURE, response.vehicleStatusAtReturn());
        assertEquals(VehicleStatus.MECHANICAL_FAILURE, rentedVehicle.getStatus());
        assertEquals("Falla detectada en transmision automatica", rentedVehicle.getStatusNotes());
    }

    @Test
    void returnRental_shouldSetVehicleToMaintenance_whenReturnedWithMaintenanceAndNotes() {
        Vehicle rentedVehicle = buildVehicle(5L, "GHI-301-E", new BigDecimal("1450.00"), VehicleStatus.RENTED);
        Rental activeRental = buildActiveRental(13L, rentedVehicle, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));

        RentalReturnRequestDto returnRequest = new RentalReturnRequestDto(
                LocalDate.of(2026, 12, 22),
                VehicleStatus.MAINTENANCE,
                false,
                "Requiere cambio de aceite y alineacion"
        );

        when(rentalRepository.findDetailById(13L)).thenReturn(Optional.of(activeRental));
        when(employeeRepository.findByUsernameIgnoreCaseAndActiveTrue("carlos.mendoza"))
                .thenReturn(Optional.of(employee));
        when(vehicleRepository.save(any(Vehicle.class))).thenAnswer(inv -> inv.getArgument(0));
        when(rentalRepository.save(any(Rental.class))).thenAnswer(inv -> inv.getArgument(0));

        RentalResponseDto response = rentalService.returnRental(13L, returnRequest, "carlos.mendoza");

        assertEquals(VehicleStatus.MAINTENANCE, rentedVehicle.getStatus());
        assertEquals(VehicleStatus.MAINTENANCE, response.vehicleStatusAtReturn());
    }

    @Test
    void returnRental_shouldThrowBusinessRule_whenFailureReportedWithoutNotes() {
        Vehicle rentedVehicle = buildVehicle(5L, "GHI-301-E", new BigDecimal("1450.00"), VehicleStatus.RENTED);
        Rental activeRental = buildActiveRental(14L, rentedVehicle, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));

        RentalReturnRequestDto returnRequest = new RentalReturnRequestDto(
                LocalDate.of(2026, 12, 22),
                VehicleStatus.MECHANICAL_FAILURE,
                true,
                "   "
        );

        when(rentalRepository.findDetailById(14L)).thenReturn(Optional.of(activeRental));
        when(employeeRepository.findByUsernameIgnoreCaseAndActiveTrue("carlos.mendoza"))
                .thenReturn(Optional.of(employee));

        assertThrows(BusinessRuleException.class,
                () -> rentalService.returnRental(14L, returnRequest, "carlos.mendoza"));
        verify(vehicleRepository, never()).save(any());
        verify(rentalRepository, never()).save(any());
    }

    @Test
    void returnRental_shouldThrowInvalidRentalState_whenRentalAlreadyReturned() {
        Vehicle vehicle = buildVehicle(5L, "GHI-301-E", new BigDecimal("1450.00"), VehicleStatus.AVAILABLE);
        Rental returnedRental = buildActiveRental(15L, vehicle, LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 12));
        returnedRental.setStatus(RentalStatus.RETURNED);

        RentalReturnRequestDto returnRequest = new RentalReturnRequestDto(
                LocalDate.of(2026, 12, 12),
                VehicleStatus.AVAILABLE,
                false,
                null
        );

        when(rentalRepository.findDetailById(15L)).thenReturn(Optional.of(returnedRental));

        assertThrows(InvalidRentalStateException.class,
                () -> rentalService.returnRental(15L, returnRequest, "carlos.mendoza"));
    }

    @Test
    void returnRental_shouldThrowBusinessRule_whenResultingStatusIsRented() {
        Vehicle rentedVehicle = buildVehicle(5L, "GHI-301-E", new BigDecimal("1450.00"), VehicleStatus.RENTED);
        Rental activeRental = buildActiveRental(16L, rentedVehicle, LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 22));

        RentalReturnRequestDto returnRequest = new RentalReturnRequestDto(
                LocalDate.of(2026, 12, 22),
                VehicleStatus.RENTED,
                false,
                null
        );

        when(rentalRepository.findDetailById(16L)).thenReturn(Optional.of(activeRental));
        when(employeeRepository.findByUsernameIgnoreCaseAndActiveTrue("carlos.mendoza"))
                .thenReturn(Optional.of(employee));

        assertThrows(BusinessRuleException.class,
                () -> rentalService.returnRental(16L, returnRequest, "carlos.mendoza"));
    }

    private Vehicle buildVehicle(Long id, String plate, BigDecimal dailyRate, VehicleStatus status) {
        return Vehicle.builder()
                .id(id)
                .category(suvCategory)
                .brand("Toyota")
                .model("RAV4")
                .modelYear(2024)
                .licensePlate(plate)
                .color("Rojo")
                .characteristics("Motor 2.5L AWD")
                .dailyRate(dailyRate)
                .status(status)
                .build();
    }

    private Rental buildActiveRental(Long id, Vehicle vehicle, LocalDate start, LocalDate expectedEnd) {
        return Rental.builder()
                .id(id)
                .rentalCode("RNT-2026-0010")
                .customer(customer)
                .vehicle(vehicle)
                .employee(employee)
                .startDate(start)
                .expectedEndDate(expectedEnd)
                .dailyRateApplied(vehicle.getDailyRate())
                .plannedDays(2)
                .estimatedTotal(new BigDecimal("2900.00"))
                .lateFeeApplied(BigDecimal.ZERO)
                .vehicleStatusAtStart(VehicleStatus.AVAILABLE)
                .status(RentalStatus.ACTIVE)
                .build();
    }
}
