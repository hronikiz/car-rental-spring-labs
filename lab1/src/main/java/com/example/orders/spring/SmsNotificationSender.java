package com.example.orders.spring;

import org.springframework.stereotype.Component;

@Component("smsSender")
public class SmsNotificationSender implements NotificationSender {
    public void send(Order o, String m) {
        System.out.println("SMS -> " + o.phone() + ": " + m);
    }
}
