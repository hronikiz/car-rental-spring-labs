package com.carrental.service;

import com.carrental.entity.CarCategory;
import com.carrental.entity.RentalStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Итог операции с арендой в виде простых данных. Собирается внутри транзакции сервиса,
 * поэтому ConsoleRunner может печатать связанные данные без LazyInitializationException.
 */
public record RentalReceipt(Long rentalId,
                            String customerName,
                            String carPlate,
                            String carModel,
                            CarCategory category,
                            LocalDate startDate,
                            LocalDate endDate,
                            int days,
                            BigDecimal basePrice,
                            BigDecimal discount,
                            BigDecimal optionsPrice,
                            BigDecimal totalPrice,
                            BigDecimal deposit,
                            RentalStatus status,
                            List<String> options) {
}
