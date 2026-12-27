package com.vehiclerental.service;

import com.vehiclerental.dto.rental.RentalCreateRequestDto;
import com.vehiclerental.dto.rental.RentalResponseDto;
import com.vehiclerental.dto.rental.RentalReturnRequestDto;
import com.vehiclerental.dto.rental.TariffBreakdown;
import com.vehiclerental.exception.BusinessRuleException;
import com.vehiclerental.exception.InvalidRentalStateException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.mapper.RentalMapper;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.Employee;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.model.enums.VehicleStatus;
import com.vehiclerental.repository.EmployeeRepository;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.VehicleRepository;
import com.vehiclerental.strategy.TariffCalculatorService;
import jakarta.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio central del ciclo de vida de rentas y devoluciones.
 */
@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final CustomerService customerService;
    private final VehicleService vehicleService;
    private final VehicleRepository vehicleRepository;
    private final EmployeeRepository employeeRepository;
    private final TariffCalculatorService tariffCalculatorService;
    private final RentalMapper rentalMapper;

    public RentalService(
            RentalRepository rentalRepository,
            CustomerService customerService,
            VehicleService vehicleService,
            VehicleRepository vehicleRepository,
            EmployeeRepository employeeRepository,
            TariffCalculatorService tariffCalculatorService,
            RentalMapper rentalMapper
    ) {
        this.rentalRepository = rentalRepository;
        this.customerService = customerService;
        this.vehicleService = vehicleService;
        this.vehicleRepository = vehicleRepository;
        this.employeeRepository = employeeRepository;
        this.tariffCalculatorService = tariffCalculatorService;
        this.rentalMapper = rentalMapper;
    }

    @Transactional(readOnly = true)
    public List<RentalResponseDto> listAll(RentalStatus status) {
        Specification<Rental> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
        Sort sort = Sort.by(Sort.Direction.DESC, "createdAt", "id");
        return rentalRepository.findAll(spec, sort)
                .stream()
                .map(rentalMapper::toResponseDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public RentalResponseDto getById(Long id) {
        Rental rental = rentalRepository.findDetailById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Renta no encontrada con id: " + id));
        return rentalMapper.toResponseDto(rental);
    }

    @Transactional(readOnly = true)
    public TariffBreakdown estimateTariff(Long vehicleId, LocalDate startDate, LocalDate expectedEndDate) {
        Vehicle vehicle = vehicleRepository.findWithCategoryById(vehicleId)
                .orElseThrow(() -> new ResourceNotFoundException("Vehiculo no encontrado con id: " + vehicleId));
        return tariffCalculatorService.calculateEstimated(vehicle.getDailyRate(), startDate, expectedEndDate);
    }

    @Transactional
    public RentalResponseDto createRental(RentalCreateRequestDto request, String employeeUsername) {
        Employee employee = findActiveEmployeeOrThrow(employeeUsername);
        Customer customer = customerService.getActiveCustomerEntity(request.customerId());
        Vehicle vehicle = vehicleService.validateAvailabilityForRental(request.vehicleId());

        TariffBreakdown estimate = tariffCalculatorService.calculateEstimated(
                vehicle.getDailyRate(),
                request.startDate(),
                request.expectedEndDate()
        );

        String rentalCode = generateRentalCode();
        VehicleStatus initialStatusSnapshot = vehicle.getStatus();

        vehicle.setStatus(VehicleStatus.RENTED);
        vehicle.setStatusNotes("Asignado a renta activa " + rentalCode);
        vehicleRepository.save(vehicle);

        Rental rental = Rental.builder()
                .rentalCode(rentalCode)
                .customer(customer)
                .vehicle(vehicle)
                .employee(employee)
                .startDate(request.startDate())
                .expectedEndDate(request.expectedEndDate())
                .dailyRateApplied(estimate.dailyRate())
                .plannedDays(estimate.billedDays())
                .estimatedTotal(estimate.totalAmount())
                .lateFeeApplied(BigDecimal.ZERO)
                .vehicleStatusAtStart(initialStatusSnapshot)
                .status(RentalStatus.ACTIVE)
                .notes(trimOrNull(request.notes()))
                .build();

        Rental saved = rentalRepository.save(rental);
        return rentalMapper.toResponseDto(saved);
    }

    @Transactional
    public RentalResponseDto returnRental(Long rentalId, RentalReturnRequestDto request, String employeeUsername) {
        Rental rental = rentalRepository.findDetailById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Renta no encontrada con id: " + rentalId));

        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new InvalidRentalStateException(
                    "La renta " + rental.getRentalCode() + " ya fue devuelta y cerrada previamente."
            );
        }

        Employee receivingEmployee = findActiveEmployeeOrThrow(employeeUsername);
        VehicleStatus targetVehicleStatus = resolveResultingVehicleStatus(request);
        String returnNotes = trimOrNull(request.notes());

        if ((targetVehicleStatus == VehicleStatus.MECHANICAL_FAILURE
                || targetVehicleStatus == VehicleStatus.MAINTENANCE) && returnNotes == null) {
            throw new BusinessRuleException(
                    "Debe registrar observaciones al reportar falla mecanica o enviar el vehiculo a mantenimiento."
            );
        }

        TariffBreakdown finalBreakdown = tariffCalculatorService.calculateFinal(
                rental.getDailyRateApplied(),
                rental.getStartDate(),
                rental.getExpectedEndDate(),
                request.actualReturnDate()
        );

        Vehicle vehicle = rental.getVehicle();
        vehicle.setStatus(targetVehicleStatus);
        vehicle.setStatusNotes(targetVehicleStatus == VehicleStatus.AVAILABLE ? null : returnNotes);
        vehicleRepository.save(vehicle);

        rental.setActualReturnDate(request.actualReturnDate());
        rental.setLateFeeApplied(finalBreakdown.lateFeeAmount());
        rental.setFinalTotal(finalBreakdown.totalAmount());
        rental.setVehicleStatusAtReturn(targetVehicleStatus);
        rental.setReturnEmployee(receivingEmployee);
        rental.setNotes(mergeNotes(rental.getNotes(), returnNotes));
        rental.setStatus(RentalStatus.RETURNED);

        Rental updated = rentalRepository.save(rental);
        return rentalMapper.toResponseDto(updated);
    }

    private VehicleStatus resolveResultingVehicleStatus(RentalReturnRequestDto request) {
        VehicleStatus requestedStatus = request.resultingVehicleStatus();
        if (requestedStatus == VehicleStatus.RENTED) {
            throw new BusinessRuleException(
                    "Al devolver un vehiculo su estado resultante no puede permanecer como RENTED."
            );
        }
        if (request.mechanicalFailureReported() && requestedStatus == VehicleStatus.AVAILABLE) {
            return VehicleStatus.MECHANICAL_FAILURE;
        }
        return requestedStatus;
    }

    private Employee findActiveEmployeeOrThrow(String username) {
        return employeeRepository.findByUsernameIgnoreCaseAndActiveTrue(username)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado autenticado no encontrado o inactivo."));
    }

    private String generateRentalCode() {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase();
        return "RNT-" + LocalDate.now().getYear() + "-" + suffix;
    }

    private String trimOrNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private String mergeNotes(String existingNotes, String returnNotes) {
        if (returnNotes == null) {
            return existingNotes;
        }
        if (existingNotes == null || existingNotes.isBlank()) {
            return returnNotes;
        }
        String combined = existingNotes + " | Devolucion: " + returnNotes;
        return combined.length() > 500 ? combined.substring(0, 500) : combined;
    }
}
