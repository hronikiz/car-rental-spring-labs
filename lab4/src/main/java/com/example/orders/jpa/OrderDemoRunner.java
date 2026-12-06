package com.example.orders.jpa;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
@Profile({ "jdbc", "jpa" })
@ConditionalOnProperty(name = "app.demo.enabled", havingValue = "true", matchIfMissing = true)
public class OrderDemoRunner implements CommandLineRunner {
    private final OrderStore store;

    public OrderDemoRunner(OrderStore s) {
        store = s;
    }

    public void run(String... a) {
        store.save(new Order(202, "new@example.com", "+37361111111", new BigDecimal("99.00")));
        System.out.println("Order 201 from DB: " + store.findById(201));
        System.out.println("Saved order 202: " + store.findById(202));
    }
}
