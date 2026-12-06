package com.example.orders.boot;

import java.math.BigDecimal;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app.demo")
public record DemoProperties(boolean enabled, long id, String email, String phone, BigDecimal subtotal) {
}
