package com.example.orders.boot;

import com.example.orders.boot.notification.NotificationSender;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class OrderDemoRunner implements CommandLineRunner {
    private final OrderService service;
    private final DemoProperties properties;
    private final NotificationSender sender;

    public OrderDemoRunner(OrderService s, DemoProperties p, NotificationSender sender) {
        service = s;
        properties = p;
        this.sender = sender;
    }

    public void run(String... args) {
        if (!properties.enabled()) {
            System.out.println("Order demo disabled");
            return;
        }
        Order o = service.placeOrder(properties.id(), properties.email(), properties.phone(), properties.subtotal());
        sender.send(properties.phone(), "Order " + o.id() + " total=" + o.total());
    }
}
