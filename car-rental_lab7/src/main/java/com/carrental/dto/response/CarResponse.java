package com.carrental.dto.response;

import com.carrental.entity.CarCategory;
import com.carrental.entity.CarStatus;

import java.math.BigDecimal;

public record CarResponse(Long id, String plateNumber, String model, CarCategory category,
                          BigDecimal dailyRate, CarStatus status) {
}
