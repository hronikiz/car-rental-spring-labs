package com.example.relations;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItemEntity {
    @Id
    @GeneratedValue
    private Long id;
    @ManyToOne(optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private OrderEntity order;
    @ManyToOne(optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private ProductEntity product;
    private int quantity;
    private BigDecimal unitPrice;

    protected OrderItemEntity() {
    }

    public OrderItemEntity(ProductEntity p, int q, BigDecimal u) {
        product = p;
        quantity = q;
        unitPrice = u;
    }

    void setOrder(OrderEntity o) {
        order = o;
    }
}
