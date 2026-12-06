package com.example.relations;

import jakarta.persistence.*;
import java.util.*;

@Entity
public class LabelEntity {
    @Id
    @GeneratedValue
    private Long id;
    @Column(unique = true)
    private String name;
    @ManyToMany(mappedBy = "labels")
    private Set<OrderEntity> orders = new HashSet<>();

    protected LabelEntity() {
    }

    public LabelEntity(String n) {
        name = n;
    }

    Set<OrderEntity> getOrders() {
        return orders;
    }
}
