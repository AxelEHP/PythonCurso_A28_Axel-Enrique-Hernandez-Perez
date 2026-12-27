package com.vehiclerental.repository;

import com.vehiclerental.model.Employee;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/**
 * Repositorio JPA para la gestion de empleados autenticados.
 */
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    Optional<Employee> findByUsernameIgnoreCaseAndActiveTrue(String username);

    @Query("""
            SELECT e FROM Employee e
            WHERE e.active = true
              AND (LOWER(e.username) = LOWER(:identifier)
                   OR LOWER(e.employeeNumber) = LOWER(:identifier))
            """)
    Optional<Employee> findActiveByUsernameOrEmployeeNumber(@Param("identifier") String identifier);
}
