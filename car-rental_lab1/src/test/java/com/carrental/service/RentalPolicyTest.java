package com.carrental.service;

import com.carrental.exception.BusinessRuleViolationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Unit-тесты правил варианта 19 без Spring и без БД. */
class RentalPolicyTest {

    private static final BigDecimal RATE = new BigDecimal("50.00");
    private static final BigDecimal NO_OPTIONS = BigDecimal.ZERO;

    @Test
    void thirteenDaysHaveNoDiscount() {
        RentalPolicy.PriceBreakdown p = RentalPolicy.calculatePrice(RATE, 13, NO_OPTIONS);

        assertEquals(new BigDecimal("650.00"), p.basePrice());
        assertEquals(new BigDecimal("0.00"), p.discount());
        assertEquals(new BigDecimal("650.00"), p.totalPrice());
    }

    @Test
    void fourteenDaysGetTwelvePercentDiscount() {
        RentalPolicy.PriceBreakdown p = RentalPolicy.calculatePrice(RATE, 14, NO_OPTIONS);

        assertEquals(new BigDecimal("700.00"), p.basePrice());
        assertEquals(new BigDecimal("84.00"), p.discount());
        assertEquals(new BigDecimal("616.00"), p.totalPrice());
    }

    @Test
    void discountAppliesOnlyToBasePriceNotToOptions() {
        // опции 5.50 в день × 15 дней = 82.50 — без скидки
        RentalPolicy.PriceBreakdown p = RentalPolicy.calculatePrice(RATE, 15, new BigDecimal("5.50"));

        assertEquals(new BigDecimal("750.00"), p.basePrice());
        assertEquals(new BigDecimal("90.00"), p.discount());
        assertEquals(new BigDecimal("82.50"), p.optionsPrice());
        assertEquals(new BigDecimal("742.50"), p.totalPrice());
    }

    @Test
    void daysOutsideOneToSixtyAreRejected() {
        assertThrows(BusinessRuleViolationException.class, () -> RentalPolicy.requireValidDays(0));
        assertThrows(BusinessRuleViolationException.class, () -> RentalPolicy.requireValidDays(61));
        assertThrows(BusinessRuleViolationException.class, () -> RentalPolicy.requireValidDays(-5));
    }

    @Test
    void boundaryDaysAreAccepted() {
        assertDoesNotThrow(() -> RentalPolicy.requireValidDays(1));
        assertDoesNotThrow(() -> RentalPolicy.requireValidDays(60));
    }
}
