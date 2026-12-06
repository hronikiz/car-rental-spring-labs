package com.example.orders.clean;

public class EmailNotificationSender implements NotificationSender {
    public void send(Order o, String m) {
        System.out.println("EMAIL -> " + o.email() + ": " + m);
    }
}
