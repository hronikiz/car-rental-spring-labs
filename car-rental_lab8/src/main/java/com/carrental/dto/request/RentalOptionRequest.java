package com.carrental.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RentalOptionRequest(
        @NotNull(message = "ID дополнительной опции обязателен")
        @Positive(message = "ID дополнительной опции должен быть положительным") Long optionId) {
}
