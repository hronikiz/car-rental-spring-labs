package com.carrental.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.List;

public record CreateRentalRequest(
        @NotNull(message = "Клиент обязателен") @Positive(message = "ID клиента должен быть положительным") Long customerId,
        @NotNull(message = "Автомобиль обязателен") @Positive(message = "ID автомобиля должен быть положительным") Long carId,
        @NotNull(message = "Дата начала обязательна")
        @FutureOrPresent(message = "Дата начала не может быть в прошлом") LocalDate startDate,
        @Min(value = 1, message = "Минимальный срок аренды — 1 день")
        @Max(value = 60, message = "Максимальный срок аренды — 60 дней") int days,
        List<@NotNull(message = "Список опций не должен содержать пустые элементы")
                @Valid RentalOptionRequest> options) {
}
