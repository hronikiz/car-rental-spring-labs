package com.example.orders.spring;

public interface NotificationSender {
    void send(Order order, String message);
}
