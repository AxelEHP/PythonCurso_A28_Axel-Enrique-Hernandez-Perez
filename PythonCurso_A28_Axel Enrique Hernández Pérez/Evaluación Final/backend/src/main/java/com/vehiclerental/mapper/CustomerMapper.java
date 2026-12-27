package com.vehiclerental.mapper;

import com.vehiclerental.dto.customer.CustomerRequestDto;
import com.vehiclerental.dto.customer.CustomerResponseDto;
import com.vehiclerental.model.Customer;
import org.springframework.stereotype.Component;

/**
 * Mapeador entre la entidad Customer y sus DTOs de entrada y salida.
 */
@Component
public class CustomerMapper {

    public Customer toEntity(CustomerRequestDto dto) {
        return Customer.builder()
                .fullName(dto.fullName().trim())
                .address(dto.address().trim())
                .birthDate(dto.birthDate())
                .phone(dto.phone().trim())
                .active(dto.active() != null ? dto.active() : Boolean.TRUE)
                .build();
    }

    public void updateEntity(Customer customer, CustomerRequestDto dto) {
        customer.setFullName(dto.fullName().trim());
        customer.setAddress(dto.address().trim());
        customer.setBirthDate(dto.birthDate());
        customer.setPhone(dto.phone().trim());
        if (dto.active() != null) {
            customer.setActive(dto.active());
        }
    }

    public CustomerResponseDto toResponseDto(Customer customer) {
        return new CustomerResponseDto(
                customer.getId(),
                customer.getFullName(),
                customer.getAddress(),
                customer.getBirthDate(),
                customer.getPhone(),
                Boolean.TRUE.equals(customer.getActive()),
                customer.getCreatedAt(),
                customer.getUpdatedAt()
        );
    }
}
