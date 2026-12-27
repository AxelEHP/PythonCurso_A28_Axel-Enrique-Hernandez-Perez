package com.vehiclerental.repository;

import com.vehiclerental.model.Rental;
import com.vehiclerental.model.enums.RentalStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * Repositorio JPA para rentas, devoluciones y consultas de reportes.
 */
public interface RentalRepository extends JpaRepository<Rental, Long>, JpaSpecificationExecutor<Rental> {

    boolean existsByVehicleIdAndStatus(Long vehicleId, RentalStatus status);

    boolean existsByVehicleId(Long vehicleId);

    boolean existsByCustomerIdAndStatus(Long customerId, RentalStatus status);

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.category", "employee", "returnEmployee"})
    Optional<Rental> findDetailById(Long id);

    @Override
    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.category", "employee", "returnEmployee"})
    List<Rental> findAll(Specification<Rental> spec, Sort sort);

    @EntityGraph(attributePaths = {"customer", "vehicle", "vehicle.category", "employee", "returnEmployee"})
    List<Rental> findByStatusOrderByStartDateDescIdDesc(RentalStatus status);
}
