package com.vehiclerental.controller;

import com.vehiclerental.dto.rental.RentalResponseDto;
import com.vehiclerental.dto.report.AvailabilityReportDto;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.service.ReportService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para los reportes operativos del sistema.
 */
@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('EMPLOYEE')")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/rentals/history")
    public ResponseEntity<List<RentalResponseDto>> rentalHistory(
            @RequestParam(required = false) RentalStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate
    ) {
        return ResponseEntity.ok(reportService.getRentalHistory(status, fromDate, toDate));
    }

    @GetMapping("/rentals/active")
    public ResponseEntity<List<RentalResponseDto>> activeRentals() {
        return ResponseEntity.ok(reportService.getActiveRentals());
    }

    @GetMapping("/vehicles/availability")
    public ResponseEntity<AvailabilityReportDto> vehicleAvailability() {
        return ResponseEntity.ok(reportService.getVehicleAvailability());
    }
}
