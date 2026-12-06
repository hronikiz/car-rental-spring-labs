package com.example.orders.spring;

import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class OrderValidator {
    public void validate(String e, BigDecimal s) {
        if (e == null || e.isBlank())
            throw new IllegalArgumentException("Email is required");
        if (s == null || s.signum() <= 0)
            throw new IllegalArgumentException("Subtotal must be positive");
    }
}
