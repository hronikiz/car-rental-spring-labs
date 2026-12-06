package com.example.relations;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "customers")
public class CustomerEntity {
    @Id
    @GeneratedValue
    private Long id;
    private String name;
    @Embedded
    private Address address;
    @OneToMany(mappedBy = "customer")
    private List<OrderEntity> orders = new ArrayList<>();
    @OneToOne(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true)
    private CustomerProfile profile;

    protected CustomerEntity() {
    }

    public CustomerEntity(String n, Address a) {
        name = n;
        address = a;
    }

    public void addOrder(OrderEntity o) {
        orders.add(o);
        o.setCustomer(this);
    }

    public void removeOrder(OrderEntity o) {
        orders.remove(o);
        o.setCustomer(null);
    }

    public void setProfile(CustomerProfile p) {
        profile = p;
        p.setCustomer(this);
    }

    public Long getId() {
        return id;
    }

    public List<OrderEntity> getOrders() {
        return orders;
    }
}
