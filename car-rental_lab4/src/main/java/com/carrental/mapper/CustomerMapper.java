package com.carrental.mapper;

import com.carrental.dto.response.CustomerResponse;
import com.carrental.dto.request.CreateCustomerRequest;
import com.carrental.entity.CustomerEntity;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {

    public CustomerEntity toEntity(CreateCustomerRequest request) {
        return new CustomerEntity(request.fullName(), request.email(), request.driverLicenseNumber(),
                request.driverLicenseValidUntil());
    }

    public CustomerResponse toResponse(CustomerEntity customer) {
        return new CustomerResponse(customer.getId(), customer.getFullName(), customer.getEmail(),
                customer.getDriverLicenseNumber(), customer.getDriverLicenseValidUntil());
    }
}
