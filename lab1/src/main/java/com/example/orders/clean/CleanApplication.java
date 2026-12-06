package com.example.orders.clean;

import java.math.BigDecimal;

public class CleanApplication {
    public static void main(String[] args) {
        OrderService s = new OrderService(new OrderValidator(), new InMemoryOrderRepository(),
                new PushNotificationSender());
        s.placeOrder(102, "student@example.com", "+37360000000", new BigDecimal("1500.00"));
    }
}
