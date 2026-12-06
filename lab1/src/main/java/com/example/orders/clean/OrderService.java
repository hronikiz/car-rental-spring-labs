package com.example.orders.clean;

import java.math.BigDecimal;

public class OrderService {
    private final OrderValidator validator;
    private final OrderRepository repository;
    private final NotificationSender sender;

    public OrderService(OrderValidator v, OrderRepository r, NotificationSender s) {
        validator = v;
        repository = r;
        sender = s;
    }

    public Order placeOrder(long id, String email, String phone, BigDecimal subtotal) {
        validator.validate(email, subtotal);
        BigDecimal total = subtotal.compareTo(new BigDecimal("1000")) >= 0 ? subtotal.multiply(new BigDecimal("0.90"))
                : subtotal;
        Order order = new Order(id, email, phone, subtotal, total);
        repository.save(order);
        sender.send(order, "Order " + id + " created. Total: " + total);
        return order;
    }
}
