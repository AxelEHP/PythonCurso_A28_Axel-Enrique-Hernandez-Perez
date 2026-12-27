package com.vehiclerental.controller;

import com.vehiclerental.dto.vehicle.VehicleRequestDto;
import com.vehiclerental.dto.vehicle.VehicleResponseDto;
import com.vehiclerental.dto.vehicle.VehicleStatusUpdateDto;
import com.vehiclerental.model.enums.VehicleStatus;
import com.vehiclerental.service.VehicleService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para la gestion de vehiculos y control de disponibilidad.
 */
@RestController
@RequestMapping("/api/vehicles")
@PreAuthorize("hasRole('EMPLOYEE')")
public class VehicleController {

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public ResponseEntity<List<VehicleResponseDto>> listAll(
            @RequestParam(required = false) VehicleStatus status,
            @RequestParam(required = false) Long categoryId
    ) {
        return ResponseEntity.ok(vehicleService.listFiltered(status, categoryId));
    }

    @GetMapping("/available")
    public ResponseEntity<List<VehicleResponseDto>> listAvailable() {
        return ResponseEntity.ok(vehicleService.listAvailableForRental());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(vehicleService.getById(id));
    }

    @PostMapping
    public ResponseEntity<VehicleResponseDto> create(@Valid @RequestBody VehicleRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehicleService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehicleResponseDto> update(
            @PathVariable Long id,
            @Valid @RequestBody VehicleRequestDto request
    ) {
        return ResponseEntity.ok(vehicleService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<VehicleResponseDto> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody VehicleStatusUpdateDto request
    ) {
        return ResponseEntity.ok(vehicleService.updateStatus(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        vehicleService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
