package com.vehiclerental.repository;

import com.vehiclerental.model.VehicleCategory;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio JPA para categorias de vehiculos.
 */
public interface VehicleCategoryRepository extends JpaRepository<VehicleCategory, Long> {

    List<VehicleCategory> findAllByOrderByBaseDailyRateAsc();

    Optional<VehicleCategory> findByCodeIgnoreCase(String code);
}
