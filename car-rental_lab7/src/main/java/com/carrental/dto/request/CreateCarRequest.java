package com.carrental.dto.request;

import com.carrental.entity.CarCategory;

import java.math.BigDecimal;

public record CreateCarRequest(String plateNumber, String model, CarCategory category,
                               BigDecimal dailyRate) {
}
