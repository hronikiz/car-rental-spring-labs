package com.carrental.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record CreateCustomerRequest(
        @NotBlank(message = "ФИО обязательно") String fullName,
        @NotBlank(message = "Email обязателен") @Email(message = "Укажите корректный email") String email,
        @NotBlank(message = "Номер водительского удостоверения обязателен") String driverLicenseNumber,
        @NotNull(message = "Срок действия водительского удостоверения обязателен")
        @FutureOrPresent(message = "Срок действия прав не может быть в прошлом") LocalDate driverLicenseValidUntil) {
}
