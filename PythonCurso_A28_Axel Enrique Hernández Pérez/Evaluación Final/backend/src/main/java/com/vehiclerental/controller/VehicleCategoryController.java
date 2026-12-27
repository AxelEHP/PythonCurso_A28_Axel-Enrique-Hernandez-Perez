package com.vehiclerental.controller;

import com.vehiclerental.dto.category.VehicleCategoryResponseDto;
import com.vehiclerental.service.VehicleCategoryService;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para consulta de categorias de vehiculos (Economico, Sedan, SUV).
 */
@RestController
@RequestMapping("/api/categories")
@PreAuthorize("hasRole('EMPLOYEE')")
public class VehicleCategoryController {

    private final VehicleCategoryService categoryService;

    public VehicleCategoryController(VehicleCategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<List<VehicleCategoryResponseDto>> listAll() {
        return ResponseEntity.ok(categoryService.listAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehicleCategoryResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getById(id));
    }
}
