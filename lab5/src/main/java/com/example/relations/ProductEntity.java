package com.example.relations;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class ProductEntity {
    @Id
    @GeneratedValue
    private Long id;
    @Column(unique = true)
    private String name;
    private BigDecimal price;

    protected ProductEntity() {
    }

    public ProductEntity(String n, BigDecimal p) {
        name = n;
        price = p;
    }
}
