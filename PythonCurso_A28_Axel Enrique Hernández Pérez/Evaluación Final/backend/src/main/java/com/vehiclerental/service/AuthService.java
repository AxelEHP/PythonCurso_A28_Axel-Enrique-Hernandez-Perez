package com.vehiclerental.service;

import com.vehiclerental.dto.auth.AuthResponseDto;
import com.vehiclerental.dto.auth.EmployeeProfileDto;
import com.vehiclerental.dto.auth.LoginRequestDto;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.mapper.EmployeeMapper;
import com.vehiclerental.model.Employee;
import com.vehiclerental.model.enums.EmployeeRole;
import com.vehiclerental.repository.EmployeeRepository;
import com.vehiclerental.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de autenticacion JWT y consulta de perfil del empleado autenticado.
 */
@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final EmployeeRepository employeeRepository;
    private final JwtService jwtService;
    private final EmployeeMapper employeeMapper;

    public AuthService(
            AuthenticationManager authenticationManager,
            EmployeeRepository employeeRepository,
            JwtService jwtService,
            EmployeeMapper employeeMapper
    ) {
        this.authenticationManager = authenticationManager;
        this.employeeRepository = employeeRepository;
        this.jwtService = jwtService;
        this.employeeMapper = employeeMapper;
    }

    @Transactional(readOnly = true)
    public AuthResponseDto login(LoginRequestDto request) {
        String identifier = request.username().trim();
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(identifier, request.password())
        );

        Employee employee = employeeRepository.findActiveByUsernameOrEmployeeNumber(identifier)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado no encontrado o inactivo."));

        if (employee.getRole() != EmployeeRole.EMPLOYEE || !Boolean.TRUE.equals(employee.getActive())) {
            throw new DisabledException("El empleado no cuenta con acceso activo.");
        }

        String token = jwtService.generateToken(employee);
        EmployeeProfileDto profile = employeeMapper.toProfileDto(employee);
        return new AuthResponseDto(token, "Bearer", jwtService.getExpirationMs(), profile);
    }

    @Transactional(readOnly = true)
    public EmployeeProfileDto getCurrentProfile(String username) {
        Employee employee = employeeRepository.findByUsernameIgnoreCaseAndActiveTrue(username)
                .orElseThrow(() -> new ResourceNotFoundException("Empleado autenticado no encontrado."));
        return employeeMapper.toProfileDto(employee);
    }
}
