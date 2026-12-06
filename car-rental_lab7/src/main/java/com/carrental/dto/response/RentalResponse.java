package com.carrental.dto.response;

import com.carrental.entity.CarCategory;
import com.carrental.entity.RentalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RentalResponse(Long id, String customerName, String carPlate, String carModel,
                             CarCategory category, LocalDate startDate, LocalDate endDate,
                             int days, BigDecimal basePrice, BigDecimal discount,
                             BigDecimal optionsPrice, BigDecimal totalPrice, BigDecimal deposit,
                             RentalStatus status, List<String> options) {
}
