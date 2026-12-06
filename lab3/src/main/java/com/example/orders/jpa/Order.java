package com.example.orders.jpa;

import java.math.BigDecimal;

public record Order(long id, String email, String phone, BigDecimal total) {
}
