package com.carrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/**
 * Арендатор. Не зависит от жизненного цикла аренды: связь идёт только от аренды к клиенту,
 * обратной коллекции rentals здесь намеренно нет.
 */
@Entity
@Table(name = "customers")
public class CustomerEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "driver_license_number", nullable = false)
    private String driverLicenseNumber;

    @Column(name = "driver_license_valid_until", nullable = false)
    private LocalDate driverLicenseValidUntil;

    protected CustomerEntity() {
        // нужен JPA
    }

    public CustomerEntity(String fullName, String email, String driverLicenseNumber,
                          LocalDate driverLicenseValidUntil) {
        this.fullName = fullName;
        this.email = email;
        this.driverLicenseNumber = driverLicenseNumber;
        this.driverLicenseValidUntil = driverLicenseValidUntil;
    }

    /** Права действуют, если срок их действия не раньше указанной даты. */
    public boolean isLicenseValidOn(LocalDate date) {
        return !driverLicenseValidUntil.isBefore(date);
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getDriverLicenseNumber() {
        return driverLicenseNumber;
    }

    public LocalDate getDriverLicenseValidUntil() {
        return driverLicenseValidUntil;
    }
}
