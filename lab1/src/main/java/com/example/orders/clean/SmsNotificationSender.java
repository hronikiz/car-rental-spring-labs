package com.example.orders.clean;

public class SmsNotificationSender implements NotificationSender {
    public void send(Order o, String m) {
        System.out.println("SMS -> " + o.phone() + ": " + m);
    }
}
