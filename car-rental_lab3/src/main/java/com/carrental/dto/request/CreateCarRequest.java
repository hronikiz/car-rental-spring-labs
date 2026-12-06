package com.carrental.dto.request;

import com.carrental.entity.CarCategory;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateCarRequest(
        @NotBlank(message = "Номер автомобиля обязателен") String plateNumber,
        @NotBlank(message = "Модель обязательна") String model,
        @NotNull(message = "Категория обязательна") CarCategory category,
        @NotNull(message = "Дневной тариф обязателен")
        @DecimalMin(value = "0.01", message = "Дневной тариф должен быть больше нуля") BigDecimal dailyRate) {
}
