package com.example.orders.boot.notification;

public interface NotificationSender {
    void send(String recipient, String message);
}
