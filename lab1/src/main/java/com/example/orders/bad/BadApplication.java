package com.example.orders.bad;

import java.math.BigDecimal;

public class BadApplication {
    public static void main(String[] args) {
        new OrderService().placeOrder(101, "student@example.com", "+37360000000", new BigDecimal("1500.00"));
    }
}
