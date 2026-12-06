package com.example.orders.spring;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import java.math.BigDecimal;

public class SpringApplication {
    public static void main(String[] args) {
        try (var context = new AnnotationConfigApplicationContext(ApplicationConfig.class)) {
            context.getBean(OrderService.class).placeOrder(103, "student@example.com", "+37360000000",
                    new BigDecimal("1500.00"));
        }
    }
}
