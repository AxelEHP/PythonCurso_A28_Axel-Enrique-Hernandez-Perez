package com.vehiclerental.mapper;

import com.vehiclerental.dto.auth.EmployeeProfileDto;
import com.vehiclerental.model.Employee;
import org.springframework.stereotype.Component;

/**
 * Mapeador entre la entidad Employee y su DTO publico.
 */
@Component
public class EmployeeMapper {

    public EmployeeProfileDto toProfileDto(Employee employee) {
        return new EmployeeProfileDto(
                employee.getId(),
                employee.getEmployeeNumber(),
                employee.getFullName(),
                employee.getBirthDate(),
                employee.getPhone(),
                employee.getUsername(),
                employee.getRole(),
                Boolean.TRUE.equals(employee.getActive())
        );
    }
}
