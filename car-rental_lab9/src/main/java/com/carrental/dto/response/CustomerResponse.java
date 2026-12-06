package com.carrental.dto.response;

import java.time.LocalDate;

public record CustomerResponse(Long id, String fullName, String email, String driverLicenseNumber,
                               LocalDate driverLicenseValidUntil) {
}
