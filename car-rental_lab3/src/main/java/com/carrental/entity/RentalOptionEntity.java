package com.carrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Дополнительная опция аренды (GPS, детское кресло ...). Справочник.
 * <p>
 * Обратная (невладеющая) сторона связи @ManyToMany: таблицей связи управляет
 * {@link CarRentalEntity#getOptions()}. Каскадов нет, поэтому опция не удаляется вместе с арендой.
 */
@Entity
@Table(name = "rental_options")
public class RentalOptionEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "price_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;

    @ManyToMany(mappedBy = "options")
    private Set<CarRentalEntity> rentals = new HashSet<>();

    protected RentalOptionEntity() {
        // нужен JPA
    }

    public RentalOptionEntity(String name, BigDecimal pricePerDay) {
        this.name = name;
        this.pricePerDay = pricePerDay;
    }

    // Эти методы вызывает только владеющая сторона (CarRentalEntity) из своих helper-методов.
    void linkRental(CarRentalEntity rental) {
        rentals.add(rental);
    }

    void unlinkRental(CarRentalEntity rental) {
        rentals.remove(rental);
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPricePerDay() {
        return pricePerDay;
    }

    public Set<CarRentalEntity> getRentals() {
        return Collections.unmodifiableSet(rentals);
    }

    // Бизнес-ключ — название (оно уникально): корректная работа в HashSet.
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RentalOptionEntity other)) {
            return false;
        }
        return getName() != null && getName().equals(other.getName());
    }

    @Override
    public int hashCode() {
        return getName() == null ? 0 : getName().hashCode();
    }
}
