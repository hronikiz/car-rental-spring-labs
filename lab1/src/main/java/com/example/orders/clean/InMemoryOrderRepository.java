package com.example.orders.clean;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryOrderRepository implements OrderRepository {
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();

    public void save(Order o) {
        orders.put(o.id(), o);
        System.out.println("ORDER SAVED IN MEMORY -> id=" + o.id() + ", total=" + o.total());
    }

    public Map<Long, Order> findAll() {
        return Map.copyOf(orders);
    }
}
