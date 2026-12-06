package com.example.relations;

import jakarta.persistence.Embeddable;

@Embeddable
public class Address {
    private String city;
    private String street;

    protected Address() {
    }

    public Address(String c, String s) {
        city = c;
        street = s;
    }

    public String toString() {
        return city + ", " + street;
    }
}
