package com.example.orders.bad;

public class ConsoleOrderRepository {
    public void save(Order o) {
        System.out.println("ORDER SAVED -> id=" + o.id() + ", total=" + o.total());
    }
}
