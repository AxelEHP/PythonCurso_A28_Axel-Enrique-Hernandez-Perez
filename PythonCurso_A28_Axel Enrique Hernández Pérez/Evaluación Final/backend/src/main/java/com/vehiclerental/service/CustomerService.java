package com.vehiclerental.service;

import com.vehiclerental.config.AppRentalProperties;
import com.vehiclerental.dto.customer.CustomerRequestDto;
import com.vehiclerental.dto.customer.CustomerResponseDto;
import com.vehiclerental.exception.BusinessRuleException;
import com.vehiclerental.exception.InvalidRentalStateException;
import com.vehiclerental.exception.ResourceNotFoundException;
import com.vehiclerental.mapper.CustomerMapper;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.RentalRepository;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de negocio para la gestion integral de clientes.
 */
@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final RentalRepository rentalRepository;
    private final CustomerMapper customerMapper;
    private final AppRentalProperties properties;

    public CustomerService(
            CustomerRepository customerRepository,
            RentalRepository rentalRepository,
            CustomerMapper customerMapper,
            AppRentalProperties properties
    ) {
        this.customerRepository = customerRepository;
        this.rentalRepository = rentalRepository;
        this.customerMapper = customerMapper;
        this.properties = properties;
    }

    @Transactional(readOnly = true)
    public List<CustomerResponseDto> listAll(boolean includeInactive, String search) {
        List<Customer> customers;
        if (search != null && !search.isBlank()) {
            customers = customerRepository.searchByTerm(includeInactive, search.trim());
        } else if (includeInactive) {
            customers = customerRepository.findAllByOrderByFullNameAsc();
        } else {
            customers = customerRepository.findByActiveTrueOrderByFullNameAsc();
        }
        return customers.stream().map(customerMapper::toResponseDto).toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponseDto getById(Long id) {
        return customerMapper.toResponseDto(findCustomerOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Customer getActiveCustomerEntity(Long id) {
        Customer customer = findCustomerOrThrow(id);
        if (!Boolean.TRUE.equals(customer.getActive())) {
            throw new BusinessRuleException("El cliente se encuentra inactivo y no puede registrar rentas.");
        }
        return customer;
    }

    @Transactional
    public CustomerResponseDto create(CustomerRequestDto request) {
        validateMinimumAge(request.birthDate());
        Customer customer = customerMapper.toEntity(request);
        Customer saved = customerRepository.save(customer);
        return customerMapper.toResponseDto(saved);
    }

    @Transactional
    public CustomerResponseDto update(Long id, CustomerRequestDto request) {
        validateMinimumAge(request.birthDate());
        Customer existing = findCustomerOrThrow(id);

        if (Boolean.FALSE.equals(request.active())
                && rentalRepository.existsByCustomerIdAndStatus(id, RentalStatus.ACTIVE)) {
            throw new InvalidRentalStateException(
                    "No se puede desactivar un cliente mientras mantenga una renta activa."
            );
        }

        customerMapper.updateEntity(existing, request);
        Customer updated = customerRepository.save(existing);
        return customerMapper.toResponseDto(updated);
    }

    @Transactional
    public void deactivate(Long id) {
        Customer existing = findCustomerOrThrow(id);
        if (rentalRepository.existsByCustomerIdAndStatus(id, RentalStatus.ACTIVE)) {
            throw new InvalidRentalStateException(
                    "No se puede desactivar el cliente porque tiene una renta activa en curso."
            );
        }
        existing.setActive(Boolean.FALSE);
        customerRepository.save(existing);
    }

    private Customer findCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
    }

    private void validateMinimumAge(LocalDate birthDate) {
        int minAge = properties.getCustomer().getMinAgeYears();
        int age = Period.between(birthDate, LocalDate.now()).getYears();
        if (age < minAge) {
            throw new BusinessRuleException(
                    "El cliente debe tener al menos " + minAge + " anos cumplidos para registrarse."
            );
        }
    }
}
