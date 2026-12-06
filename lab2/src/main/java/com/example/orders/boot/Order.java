package com.example.orders.boot;

import java.math.BigDecimal;

public record Order(long id, String email, String phone, BigDecimal subtotal, BigDecimal total) {
}
