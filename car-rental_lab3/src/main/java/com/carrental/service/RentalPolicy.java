package com.carrental.service;

import com.carrental.exception.BusinessRuleViolationException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Чистые (без Spring и БД) правила аренды варианта 19: допустимый срок и расчёт стоимости.
 * Вынесены отдельно, чтобы их можно было проверить обычным unit-тестом.
 */
public final class RentalPolicy {

    public static final int MIN_DAYS = 1;
    public static final int MAX_DAYS = 60;
    /** Начиная с этого срока (включительно) действует скидка. */
    public static final int LONG_RENTAL_FROM_DAYS = 14;
    public static final BigDecimal LONG_RENTAL_DISCOUNT_RATE = new BigDecimal("0.12");

    private RentalPolicy() {
    }

    /** Результат расчёта стоимости. Все суммы имеют scale = 2. */
    public record PriceBreakdown(BigDecimal basePrice,
                                 BigDecimal discount,
                                 BigDecimal optionsPrice,
                                 BigDecimal totalPrice) {
    }

    /** Требование 1: срок аренды 1–60 дней. */
    public static void requireValidDays(int days) {
        if (days < MIN_DAYS || days > MAX_DAYS) {
            throw new BusinessRuleViolationException(
                    "Срок аренды должен быть от %d до %d дней, получено: %d"
                            .formatted(MIN_DAYS, MAX_DAYS, days));
        }
    }

    /**
     * Требование 1: скидка 12% действует на БАЗОВУЮ стоимость (дневной тариф × дни) при сроке 14+ дней.
     * Стоимость опций скидкой не уменьшается.
     *
     * @param dailyRate         дневной тариф автомобиля
     * @param days              срок аренды (уже проверенный)
     * @param optionsPricePerDay сумма дневных цен выбранных опций
     */
    public static PriceBreakdown calculatePrice(BigDecimal dailyRate, int days, BigDecimal optionsPricePerDay) {
        BigDecimal basePrice = dailyRate.multiply(BigDecimal.valueOf(days)).setScale(2, RoundingMode.HALF_UP);

        BigDecimal discount = days >= LONG_RENTAL_FROM_DAYS
                ? basePrice.multiply(LONG_RENTAL_DISCOUNT_RATE).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2);

        BigDecimal optionsPrice = optionsPricePerDay.multiply(BigDecimal.valueOf(days))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal totalPrice = basePrice.subtract(discount).add(optionsPrice);
        return new PriceBreakdown(basePrice, discount, optionsPrice, totalPrice);
    }
}
