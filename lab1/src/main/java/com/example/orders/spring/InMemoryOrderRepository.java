package com.example.orders.spring;

import org.springframework.stereotype.Repository;
import org.springframework.context.annotation.Primary;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
@Primary
public class InMemoryOrderRepository implements OrderRepository {
    private final Map<Long, Order> orders = new ConcurrentHashMap<>();

    public void save(Order o) {
        orders.put(o.id(), o);
        System.out.println("ORDER SAVED IN MEMORY -> id=" + o.id() + ", total=" + o.total());
    }
}
