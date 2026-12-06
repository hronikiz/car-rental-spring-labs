package com.example.orders.boot.notification;

public interface SmsClient {
    void send(String phone, String message);
}
