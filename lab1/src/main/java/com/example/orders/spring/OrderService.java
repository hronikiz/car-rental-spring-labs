package com.example.orders.spring;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Qualifier;
import java.math.BigDecimal;

@Service
public class OrderService {
    private final OrderValidator validator;
    private final OrderRepository repository;
    private final NotificationSender sender;

    public OrderService(OrderValidator v, OrderRepository r, @Qualifier("pushSender") NotificationSender s) {
        validator = v;
        repository = r;
        sender = s;
    }

    public Order placeOrder(long id, String email, String phone, BigDecimal subtotal) {
        validator.validate(email, subtotal);
        BigDecimal total = subtotal.compareTo(new BigDecimal("1000")) >= 0
                ? subtotal.multiply(new BigDecimal("0.90"))
                : subtotal;
        Order o = new Order(id, email, phone, subtotal, total);
        repository.save(o);
        sender.send(o, "Order " + id + " created. Total: " + total);
        return o;
    }
}
