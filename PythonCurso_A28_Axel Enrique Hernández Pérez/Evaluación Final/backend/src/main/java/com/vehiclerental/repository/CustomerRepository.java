package com.vehiclerental.repository;

import com.vehiclerental.model.Customer;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA para operaciones sobre clientes.
 */
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    List<Customer> findByActiveTrueOrderByFullNameAsc();

    List<Customer> findAllByOrderByFullNameAsc();

    Optional<Customer> findByIdAndActiveTrue(Long id);

    @Query("""
            SELECT c FROM Customer c
            WHERE (:includeInactive = true OR c.active = true)
              AND (LOWER(c.fullName) LIKE LOWER(CONCAT('%', :search, '%'))
                   OR LOWER(c.phone) LIKE LOWER(CONCAT('%', :search, '%')))
            ORDER BY c.fullName ASC
            """)
    List<Customer> searchByTerm(
            @Param("includeInactive") boolean includeInactive,
            @Param("search") String search
    );
}
