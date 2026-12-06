package com.example.orders.boot;

import java.math.BigDecimal;
import org.springframework.stereotype.Service;

@Service
public class OrderService {
    public Order placeOrder(long id, String email, String phone, BigDecimal subtotal) {
        if (email == null || email.isBlank() || subtotal == null || subtotal.signum() <= 0)
            throw new IllegalArgumentException("Email is required and subtotal must be positive");
        BigDecimal total = subtotal.compareTo(new BigDecimal("1000")) >= 0 ? subtotal.multiply(new BigDecimal("0.90"))
                : subtotal;
        return new Order(id, email, phone, subtotal, total);
    }
}
