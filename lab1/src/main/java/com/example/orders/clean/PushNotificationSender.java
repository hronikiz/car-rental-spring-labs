package com.example.orders.clean;

public class PushNotificationSender implements NotificationSender {
    public void send(Order o, String m) {
        System.out.println("PUSH -> order=" + o.id() + ": " + m);
    }
}
