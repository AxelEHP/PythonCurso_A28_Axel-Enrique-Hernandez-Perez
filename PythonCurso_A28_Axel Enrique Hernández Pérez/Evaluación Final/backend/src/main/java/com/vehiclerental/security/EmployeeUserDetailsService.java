package com.vehiclerental.security;

import com.vehiclerental.model.Employee;
import com.vehiclerental.repository.EmployeeRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Carga empleados activos desde PostgreSQL asignando exclusivamente el rol EMPLOYEE.
 */
@Service
public class EmployeeUserDetailsService implements UserDetailsService {

    private final EmployeeRepository employeeRepository;

    public EmployeeUserDetailsService(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        Employee employee = employeeRepository.findActiveByUsernameOrEmployeeNumber(identifier)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Empleado no encontrado o inactivo: " + identifier
                ));

        return User.builder()
                .username(employee.getUsername())
                .password(employee.getPasswordHash())
                .disabled(!Boolean.TRUE.equals(employee.getActive()))
                .authorities("ROLE_" + employee.getRole().name())
                .build();
    }
}
