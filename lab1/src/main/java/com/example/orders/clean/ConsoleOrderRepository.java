package com.example.orders.clean;

public class ConsoleOrderRepository implements OrderRepository {
    public void save(Order o) {
        System.out.println("ORDER SAVED -> id=" + o.id() + ", total=" + o.total());
    }
}
