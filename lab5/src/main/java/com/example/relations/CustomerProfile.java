package com.example.relations;

import jakarta.persistence.*;

@Entity
public class CustomerProfile {
    @Id
    @GeneratedValue
    private Long id;
    @Column(unique = true, nullable = false)
    private String externalRef;
    @OneToOne(optional = false)
    @JoinColumn(name = "customer_id", unique = true)
    private CustomerEntity customer;

    protected CustomerProfile() {
    }

    public CustomerProfile(String r) {
        externalRef = r;
    }

    void setCustomer(CustomerEntity c) {
        customer = c;
    }
}
