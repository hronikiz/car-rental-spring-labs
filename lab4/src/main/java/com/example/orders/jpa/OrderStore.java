package com.example.orders.jpa;

import java.util.Optional;

public interface OrderStore {
    void save(Order order);

    Optional<Order> findById(long id);
}
