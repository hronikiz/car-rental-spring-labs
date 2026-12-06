package com.carrental.dto.request;

import java.time.LocalDate;

public record CreateCustomerRequest(String fullName, String email, String driverLicenseNumber,
                                    LocalDate driverLicenseValidUntil) {
}
