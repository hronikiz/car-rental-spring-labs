package com.example.orders.bad;

public class EmailNotificationSender {
    public void send(Order o, String m) {
        System.out.println("EMAIL -> " + o.email() + ": " + m);
    }
}
