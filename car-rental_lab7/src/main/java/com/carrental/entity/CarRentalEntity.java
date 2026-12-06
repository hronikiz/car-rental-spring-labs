package com.carrental.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Аренда автомобиля. Владеющая сторона:
 * <ul>
 *   <li>@ManyToOne на клиента и автомобиль (колонки customer_id, car_id в car_rentals);</li>
 *   <li>@ManyToMany на опции (таблица связи car_rental_options).</li>
 * </ul>
 * Срок аренды — полуинтервал [startDate; endDate): день возврата не считается занятым,
 * поэтому следующая аренда может начаться в день возврата.
 */
@Entity
@Table(name = "car_rentals")
public class CarRentalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private CustomerEntity customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "car_id", nullable = false)
    private CarEntity car;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private int days;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "base_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal basePrice;

    /** Размер скидки в деньгах (для 14+ дней — 12% от базовой стоимости). */
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal discount;

    @Column(name = "options_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal optionsPrice;

    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal deposit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RentalStatus status;

    // Без cascade: опции — справочник, их жизненный цикл не зависит от аренды.
    @ManyToMany
    @JoinTable(
            name = "car_rental_options",
            joinColumns = @JoinColumn(name = "rental_id"),
            inverseJoinColumns = @JoinColumn(name = "option_id"))
    private Set<RentalOptionEntity> options = new HashSet<>();

    protected CarRentalEntity() {
        // нужен JPA
    }

    public CarRentalEntity(CustomerEntity customer, CarEntity car, LocalDate startDate, int days,
                           BigDecimal basePrice, BigDecimal discount, BigDecimal optionsPrice,
                           BigDecimal deposit) {
        this.customer = customer;
        this.car = car;
        this.startDate = startDate;
        this.days = days;
        this.endDate = startDate.plusDays(days);
        this.basePrice = basePrice;
        this.discount = discount;
        this.optionsPrice = optionsPrice;
        this.totalPrice = basePrice.subtract(discount).add(optionsPrice);
        this.deposit = deposit;
        this.status = RentalStatus.ACTIVE;
    }

    // ---- helper-методы: держат обе Java-стороны связи согласованными ----

    public void addOption(RentalOptionEntity option) {
        options.add(option);
        option.linkRental(this);
    }

    public void removeOption(RentalOptionEntity option) {
        options.remove(option);
        option.unlinkRental(this);
    }

    public void clearOptions() {
        for (RentalOptionEntity option : new ArrayList<>(options)) {
            removeOption(option);
        }
    }

    /** Возврат автомобиля: аренда завершена. */
    public void complete() {
        this.status = RentalStatus.COMPLETED;
    }

    public Long getId() {
        return id;
    }

    public CustomerEntity getCustomer() {
        return customer;
    }

    public CarEntity getCar() {
        return car;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public int getDays() {
        return days;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public BigDecimal getDiscount() {
        return discount;
    }

    public BigDecimal getOptionsPrice() {
        return optionsPrice;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public BigDecimal getDeposit() {
        return deposit;
    }

    public RentalStatus getStatus() {
        return status;
    }

    public Set<RentalOptionEntity> getOptions() {
        return Collections.unmodifiableSet(options);
    }
}
