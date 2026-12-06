package com.example.orders.spring;

import org.springframework.stereotype.Component;

@Component("pushSender")
public class PushNotificationSender implements NotificationSender {
    public void send(Order o, String m) {
        System.out.println("PUSH -> order=" + o.id() + ": " + m);
    }
}
