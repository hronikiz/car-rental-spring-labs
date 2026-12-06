package com.example.relations;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "orders")
public class OrderEntity {
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItemEntity> items = new ArrayList<>();
    @ManyToMany
    @JoinTable(
            name = "order_labels",
            joinColumns = @JoinColumn(name = "order_id"),
            inverseJoinColumns = @JoinColumn(name = "label_id"))
    private Set<LabelEntity> labels = new HashSet<>();

    protected OrderEntity() {
    }

    public void setCustomer(CustomerEntity c) {
        customer = c;
    }

    public void addItem(OrderItemEntity i) {
        items.add(i);
        i.setOrder(this);
    }

    public void removeItem(OrderItemEntity i) {
        items.remove(i);
        i.setOrder(null);
    }

    public void addLabel(LabelEntity l) {
        labels.add(l);
        l.getOrders().add(this);
    }

    public Long getId() {
        return id;
    }

    public List<OrderItemEntity> getItems() {
        return items;
    }
}
