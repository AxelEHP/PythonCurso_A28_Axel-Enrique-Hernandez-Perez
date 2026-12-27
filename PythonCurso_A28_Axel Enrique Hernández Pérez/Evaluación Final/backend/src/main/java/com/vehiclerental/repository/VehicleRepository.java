package com.vehiclerental.repository;

import com.vehiclerental.model.Vehicle;
import com.vehiclerental.model.enums.VehicleStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Repositorio JPA para vehiculos de la flota.
 */
public interface VehicleRepository extends JpaRepository<Vehicle, Long>, JpaSpecificationExecutor<Vehicle> {

    @Override
    @EntityGraph(attributePaths = {"category"})
    List<Vehicle> findAll(Specification<Vehicle> spec, Sort sort);

    @EntityGraph(attributePaths = {"category"})
    Optional<Vehicle> findWithCategoryById(Long id);

    @EntityGraph(attributePaths = {"category"})
    List<Vehicle> findByStatusOrderByBrandAscModelAsc(VehicleStatus status);

    @EntityGraph(attributePaths = {"category"})
    List<Vehicle> findAllByOrderByCategoryIdAscBrandAscModelAsc();

    boolean existsByLicensePlateIgnoreCase(String licensePlate);

    boolean existsByLicensePlateIgnoreCaseAndIdNot(String licensePlate, Long id);
}
