package com.vehiclerental.service;

import com.vehiclerental.dto.rental.RentalResponseDto;
import com.vehiclerental.dto.report.AvailabilityReportDto;
import com.vehiclerental.dto.report.CategoryAvailabilityDto;
import com.vehiclerental.dto.vehicle.VehicleResponseDto;
import com.vehiclerental.exception.BusinessRuleException;
import com.vehiclerental.mapper.RentalMapper;
import com.vehiclerental.mapper.VehicleMapper;
import com.vehiclerental.model.Rental;
import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.VehicleCategory;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.model.enums.VehicleStatus;
import com.vehiclerental.repository.RentalRepository;
import com.vehiclerental.repository.VehicleCategoryRepository;
import com.vehiclerental.repository.VehicleRepository;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio generador de los reportes operativos basicos del sistema.
 */
@Service
public class ReportService {

    private final RentalRepository rentalRepository;
    private final VehicleRepository vehicleRepository;
    private final VehicleCategoryRepository categoryRepository;
    private final RentalMapper rentalMapper;
    private final VehicleMapper vehicleMapper;

    public ReportService(
            RentalRepository rentalRepository,
            VehicleRepository vehicleRepository,
            VehicleCategoryRepository categoryRepository,
            RentalMapper rentalMapper,
            VehicleMapper vehicleMapper
    ) {
        this.rentalRepository = rentalRepository;
        this.vehicleRepository = vehicleRepository;
        this.categoryRepository = categoryRepository;
        this.rentalMapper = rentalMapper;
        this.vehicleMapper = vehicleMapper;
    }

    /**
     * Reporte 1: Rentas realizadas (historico completo filtrable por estado y rango de fechas).
     */
    @Transactional(readOnly = true)
    public List<RentalResponseDto> getRentalHistory(RentalStatus status, LocalDate fromDate, LocalDate toDate) {
        if (fromDate != null && toDate != null && toDate.isBefore(fromDate)) {
            throw new BusinessRuleException("La fecha final del filtro no puede ser anterior a la fecha inicial.");
        }

        Specification<Rental> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), fromDate));
            }
            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("startDate"), toDate));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };

        Sort sort = Sort.by(Sort.Direction.DESC, "startDate", "id");
        return rentalRepository.findAll(spec, sort)
                .stream()
                .map(rentalMapper::toResponseDto)
                .toList();
    }

    /**
     * Reporte 2: Rentas activas en curso.
     */
    @Transactional(readOnly = true)
    public List<RentalResponseDto> getActiveRentals() {
        return rentalRepository.findByStatusOrderByStartDateDescIdDesc(RentalStatus.ACTIVE)
                .stream()
                .map(rentalMapper::toResponseDto)
                .toList();
    }

    /**
     * Reporte 3: Disponibilidad de vehiculos desglosada por estado y categoria.
     */
    @Transactional(readOnly = true)
    public AvailabilityReportDto getVehicleAvailability() {
        List<VehicleCategory> categories = categoryRepository.findAllByOrderByBaseDailyRateAsc();
        List<Vehicle> allVehicles = vehicleRepository.findAllByOrderByCategoryIdAscBrandAscModelAsc();

        Map<Long, List<Vehicle>> vehiclesByCategory = allVehicles.stream()
                .collect(Collectors.groupingBy(v -> v.getCategory().getId()));

        List<CategoryAvailabilityDto> categorySummaries = categories.stream()
                .map(category -> buildCategorySummary(
                        category,
                        vehiclesByCategory.getOrDefault(category.getId(), List.of())
                ))
                .toList();

        long available = countByStatus(allVehicles, VehicleStatus.AVAILABLE);
        long rented = countByStatus(allVehicles, VehicleStatus.RENTED);
        long mechanicalFailure = countByStatus(allVehicles, VehicleStatus.MECHANICAL_FAILURE);
        long maintenance = countByStatus(allVehicles, VehicleStatus.MAINTENANCE);

        List<VehicleResponseDto> vehicleDtos = allVehicles.stream()
                .map(vehicleMapper::toResponseDto)
                .toList();

        return new AvailabilityReportDto(
                allVehicles.size(),
                available,
                rented,
                mechanicalFailure,
                maintenance,
                categorySummaries,
                vehicleDtos
        );
    }

    private CategoryAvailabilityDto buildCategorySummary(VehicleCategory category, List<Vehicle> vehicles) {
        return new CategoryAvailabilityDto(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getBaseDailyRate(),
                vehicles.size(),
                countByStatus(vehicles, VehicleStatus.AVAILABLE),
                countByStatus(vehicles, VehicleStatus.RENTED),
                countByStatus(vehicles, VehicleStatus.MECHANICAL_FAILURE),
                countByStatus(vehicles, VehicleStatus.MAINTENANCE)
        );
    }

    private long countByStatus(List<Vehicle> vehicles, VehicleStatus status) {
        return vehicles.stream().filter(v -> v.getStatus() == status).count();
    }
}
