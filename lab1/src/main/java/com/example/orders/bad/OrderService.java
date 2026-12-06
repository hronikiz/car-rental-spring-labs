package com.example.orders.bad;

import java.math.BigDecimal;

public class OrderService {
    public void placeOrder(long id, String email, String phone, BigDecimal subtotal) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("Email is required");
        if (subtotal == null || subtotal.signum() <= 0)
            throw new IllegalArgumentException("Subtotal must be positive");
        BigDecimal total = subtotal.compareTo(new BigDecimal("1000")) >= 0 ? subtotal.multiply(new BigDecimal("0.90"))
                : subtotal;
        Order order = new Order(id, email, phone, subtotal, total);
        new ConsoleOrderRepository().save(order);
        new EmailNotificationSender().send(order, "Order " + id + " created. Total: " + total);
    }
}
