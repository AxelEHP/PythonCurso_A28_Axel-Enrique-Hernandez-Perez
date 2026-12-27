package com.vehiclerental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.vehiclerental.dto.rental.RentalResponseDto;
import com.vehiclerental.dto.report.AvailabilityReportDto;
import com.vehiclerental.exception.BusinessRuleException;
import com.vehiclerental.mapper.RentalMapper;
import com.vehiclerental.mapper.VehicleMapper;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Employee;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleCategory;
import com.vehiclerental.model.enums.EmployeeRole;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.model.enums.VehicleStatus;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.VehicleCategoryRepository;
import com.vehiclerental.repository.VehicleRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private VehicleRepository vehicleRepository;

    @Mock
    private VehicleCategoryRepository categoryRepository;

    private ReportService reportService;

    private VehicleCategory ecoCategory;
    private VehicleCategory suvCategory;

    @BeforeEach
    void setUp() {
        reportService = new ReportService(
                rentalRepository,
                vehicleRepository,
                categoryRepository,
                new RentalMapper(),
                new VehicleMapper()
        );

        ecoCategory = VehicleCategory.builder()
                .id(1L)
                .code("ECONOMICO")
                .name("Económico")
                .description("Compacto")
                .features("A/C")
                .baseDailyRate(new BigDecimal("650.00"))
                .build();

        suvCategory = VehicleCategory.builder()
                .id(3L)
                .code("SUV")
                .name("SUV")
                .description("Camioneta")
                .features("AWD")
                .baseDailyRate(new BigDecimal("1450.00"))
                .build();
    }

    @Test
    void getVehicleAvailability_shouldAggregateCountsOverallAndByCategory() {
        Vehicle v1 = Vehicle.builder()
                .id(1L).category(ecoCategory).brand("Nissan").model("March").modelYear(2024)
                .licensePlate("ABC-101-A").color("Blanco").characteristics("5 pasajeros")
                .dailyRate(new BigDecimal("650.00")).status(VehicleStatus.AVAILABLE).build();
        Vehicle v2 = Vehicle.builder()
                .id(2L).category(ecoCategory).brand("Hyundai").model("Grand i10").modelYear(2022)
                .licensePlate("ABC-103-G").color("Rojo").characteristics("5 pasajeros")
                .dailyRate(new BigDecimal("620.00")).status(VehicleStatus.MAINTENANCE).build();
        Vehicle v3 = Vehicle.builder()
                .id(3L).category(suvCategory).brand("Toyota").model("RAV4").modelYear(2024)
                .licensePlate("GHI-301-E").color("Rojo").characteristics("AWD")
                .dailyRate(new BigDecimal("1450.00")).status(VehicleStatus.RENTED).build();
        Vehicle v4 = Vehicle.builder()
                .id(4L).category(suvCategory).brand("Mazda").model("CX-5").modelYear(2023)
                .licensePlate("GHI-302-F").color("Gris").characteristics("Piel")
                .dailyRate(new BigDecimal("1500.00")).status(VehicleStatus.MECHANICAL_FAILURE).build();

        when(categoryRepository.findAllByOrderByBaseDailyRateAsc()).thenReturn(List.of(ecoCategory, suvCategory));
        when(vehicleRepository.findAllByOrderByCategoryIdAscBrandAscModelAsc()).thenReturn(List.of(v1, v2, v3, v4));

        AvailabilityReportDto report = reportService.getVehicleAvailability();

        assertEquals(4L, report.totalVehicles());
        assertEquals(1L, report.availableCount());
        assertEquals(1L, report.rentedCount());
        assertEquals(1L, report.mechanicalFailureCount());
        assertEquals(1L, report.maintenanceCount());
        assertEquals(2, report.byCategory().size());
        assertEquals(1L, report.byCategory().get(0).availableCount());
        assertEquals(1L, report.byCategory().get(0).maintenanceCount());
        assertEquals(1L, report.byCategory().get(1).rentedCount());
        assertEquals(1L, report.byCategory().get(1).mechanicalFailureCount());
    }

    @Test
    void getRentalHistory_shouldThrowBusinessRule_whenToDateIsBeforeFromDate() {
        assertThrows(BusinessRuleException.class, () -> reportService.getRentalHistory(
                null,
                LocalDate.of(2026, 12, 20),
                LocalDate.of(2026, 12, 10)
        ));
    }

    @Test
    @SuppressWarnings("unchecked")
    void getRentalHistoryAndActiveRentals_shouldReturnMappedDtos() {
        Customer customer = Customer.builder().id(1L).fullName("Mariana Lopez").phone("5541122334").build();
        Employee employee = Employee.builder().id(1L).employeeNumber("EMP-001").fullName("Carlos Mendoza")
                .role(EmployeeRole.EMPLOYEE).build();
        Vehicle vehicle = Vehicle.builder().id(1L).category(ecoCategory).brand("Nissan").model("March")
                .modelYear(2024).licensePlate("ABC-101-A").status(VehicleStatus.RENTED).build();

        Rental activeRental = Rental.builder()
                .id(3L).rentalCode("RNT-2026-0003").customer(customer).vehicle(vehicle).employee(employee)
                .startDate(LocalDate.now().minusDays(1)).expectedEndDate(LocalDate.now().plusDays(2))
                .dailyRateApplied(new BigDecimal("650.00")).plannedDays(3)
                .estimatedTotal(new BigDecimal("1950.00")).lateFeeApplied(BigDecimal.ZERO)
                .vehicleStatusAtStart(VehicleStatus.AVAILABLE).status(RentalStatus.ACTIVE)
                .build();

        when(rentalRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of(activeRental));
        when(rentalRepository.findByStatusOrderByStartDateDescIdDesc(RentalStatus.ACTIVE))
                .thenReturn(List.of(activeRental));

        List<RentalResponseDto> history = reportService.getRentalHistory(null, null, null);
        List<RentalResponseDto> active = reportService.getActiveRentals();

        assertEquals(1, history.size());
        assertEquals("RNT-2026-0003", history.get(0).rentalCode());
        assertEquals(1, active.size());
        assertEquals(RentalStatus.ACTIVE, active.get(0).status());
    }
}
