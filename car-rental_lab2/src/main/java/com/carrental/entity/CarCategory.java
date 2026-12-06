package com.carrental.entity;

import java.math.BigDecimal;

/**
 * Категория автомобиля. От неё зависит размер залога (deposit) — требование 5 варианта 19.
 */
public enum CarCategory {
    ECONOMY("200.00"),
    COMFORT("400.00"),
    SUV("600.00"),
    PREMIUM("1000.00");

    private final BigDecimal deposit;

    CarCategory(String deposit) {
        this.deposit = new BigDecimal(deposit);
    }

    public BigDecimal getDeposit() {
        return deposit;
    }
}
