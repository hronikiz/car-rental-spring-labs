package com.example.orders.spring;

import org.springframework.stereotype.Component;

@Component("emailSender")
public class EmailNotificationSender implements NotificationSender {
    public void send(Order o, String m) {
        System.out.println("EMAIL -> " + o.email() + ": " + m);
    }
}
