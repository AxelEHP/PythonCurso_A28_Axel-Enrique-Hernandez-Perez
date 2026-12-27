package com.vehiclerental.controller;

import com.vehiclerental.dto.rental.RentalCreateRequestDto;
import com.vehiclerental.dto.rental.RentalResponseDto;
import com.vehiclerental.dto.rental.RentalReturnRequestDto;
import com.vehiclerental.dto.rental.TariffBreakdown;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.service.RentalService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el registro de rentas y procesamiento de devoluciones.
 */
@RestController
@RequestMapping("/api/rentals")
@PreAuthorize("hasRole('EMPLOYEE')")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping
    public ResponseEntity<List<RentalResponseDto>> listAll(
            @RequestParam(required = false) RentalStatus status
    ) {
        return ResponseEntity.ok(rentalService.listAll(status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<RentalResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(rentalService.getById(id));
    }

    @GetMapping("/estimate")
    public ResponseEntity<TariffBreakdown> estimateTariff(
            @RequestParam Long vehicleId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate expectedEndDate
    ) {
        return ResponseEntity.ok(rentalService.estimateTariff(vehicleId, startDate, expectedEndDate));
    }

    @PostMapping
    public ResponseEntity<RentalResponseDto> createRental(
            @Valid @RequestBody RentalCreateRequestDto request,
            Principal principal
    ) {
        RentalResponseDto created = rentalService.createRental(request, principal.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{id}/return")
    public ResponseEntity<RentalResponseDto> returnRental(
            @PathVariable Long id,
            @Valid @RequestBody RentalReturnRequestDto request,
            Principal principal
    ) {
        return ResponseEntity.ok(rentalService.returnRental(id, request, principal.getName()));
    }
}
