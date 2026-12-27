package com.vehiclerental.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.vehiclerental.config.AppRentalProperties;
import com.vehiclerental.dto.customer.CustomerRequestDto;
import com.vehiclerental.dto.customer.CustomerResponseDto;
import com.vehiclerental.exception.BusinessRuleException;
import com.vehiclerental.exception.InvalidRentalStateException;
import com.vehiclerental.mapper.CustomerMapper;
import com.vehiclerental.model.Customer;
import com.vehiclerental.model.enums.RentalStatus;
import com.vehiclerental.repository.CustomerRepository;
import com.vehiclerental.repository.RentalRepository;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private RentalRepository rentalRepository;

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        AppRentalProperties properties = new AppRentalProperties();
        properties.getCustomer().setMinAgeYears(18);

        customerService = new CustomerService(
                customerRepository,
                rentalRepository,
                new CustomerMapper(),
                properties
        );
    }

    @Test
    void create_shouldPersistCustomer_whenAgeMeetsMinimum() {
        LocalDate adultBirthDate = LocalDate.now().minusYears(25);
        CustomerRequestDto request = new CustomerRequestDto(
                "Laura Martinez Gomez",
                "Av. Insurgentes Sur 500, CDMX",
                adultBirthDate,
                "5512345678",
                true
        );

        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        CustomerResponseDto response = customerService.create(request);

        assertEquals("Laura Martinez Gomez", response.fullName());
        assertTrue(response.active());
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void create_shouldThrowBusinessRule_whenCustomerIsUnderMinimumAge() {
        LocalDate underageBirthDate = LocalDate.now().minusYears(17);
        CustomerRequestDto request = new CustomerRequestDto(
                "Diego Menor Edad",
                "Calle Falsa 123, CDMX",
                underageBirthDate,
                "5512345678",
                true
        );

        assertThrows(BusinessRuleException.class, () -> customerService.create(request));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void deactivate_shouldDeactivateCustomer_whenNoActiveRentals() {
        Customer customer = Customer.builder()
                .id(1L)
                .fullName("Mariana Lopez")
                .address("Av. Reforma 245")
                .birthDate(LocalDate.of(1991, 3, 12))
                .phone("5541122334")
                .active(true)
                .build();

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(rentalRepository.existsByCustomerIdAndStatus(1L, RentalStatus.ACTIVE)).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> inv.getArgument(0));

        customerService.deactivate(1L);

        assertFalse(customer.getActive());
        verify(customerRepository).save(customer);
    }

    @Test
    void deactivate_shouldThrowInvalidRentalState_whenCustomerHasActiveRental() {
        Customer customer = Customer.builder()
                .id(3L)
                .fullName("Valeria Navarro")
                .address("Blvd. Constitucion 1420")
                .birthDate(LocalDate.of(1996, 12, 3))
                .phone("8184567890")
                .active(true)
                .build();

        when(customerRepository.findById(3L)).thenReturn(Optional.of(customer));
        when(rentalRepository.existsByCustomerIdAndStatus(3L, RentalStatus.ACTIVE)).thenReturn(true);

        assertThrows(InvalidRentalStateException.class, () -> customerService.deactivate(3L));
        verify(customerRepository, never()).save(any());
    }

    @Test
    void update_shouldThrowInvalidRentalState_whenDeactivatingCustomerWithActiveRental() {
        Customer customer = Customer.builder()
                .id(3L)
                .fullName("Valeria Navarro")
                .address("Blvd. Constitucion 1420")
                .birthDate(LocalDate.of(1996, 12, 3))
                .phone("8184567890")
                .active(true)
                .build();

        CustomerRequestDto updateRequest = new CustomerRequestDto(
                "Valeria Navarro",
                "Blvd. Constitucion 1420",
                LocalDate.of(1996, 12, 3),
                "8184567890",
                false
        );

        when(customerRepository.findById(3L)).thenReturn(Optional.of(customer));
        when(rentalRepository.existsByCustomerIdAndStatus(3L, RentalStatus.ACTIVE)).thenReturn(true);

        assertThrows(InvalidRentalStateException.class, () -> customerService.update(3L, updateRequest));
        verify(customerRepository, never()).save(any());
    }
}
