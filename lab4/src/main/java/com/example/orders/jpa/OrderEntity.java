package com.example.orders.jpa;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "orders")
public class OrderEntity {
    @Id
    private Long id;
    @Column(nullable = false)
    private String email;
    @Column(nullable = false)
    private String phone;
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    protected OrderEntity() {
    }

    public OrderEntity(Order o) {
        id = o.id();
        email = o.email();
        phone = o.phone();
        total = o.total();
    }

    public void setTotal(BigDecimal value) {
        this.total = value;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public Order toOrder() {
        return new Order(id, email, phone, total);
    }
}
