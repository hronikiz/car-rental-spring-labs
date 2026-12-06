package com.carrental.service;

import com.carrental.entity.CarEntity;
import com.carrental.entity.CarRentalEntity;
import com.carrental.entity.CarStatus;
import com.carrental.entity.CustomerEntity;
import com.carrental.entity.RentalOptionEntity;
import com.carrental.entity.RentalStatus;
import com.carrental.exception.BusinessRuleViolationException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.repository.CarRentalRepository;
import com.carrental.repository.CarRepository;
import com.carrental.repository.CustomerRepository;
import com.carrental.repository.RentalOptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Основной сервис варианта 19: оформление аренды, возврат автомобиля, удаление завершённой аренды.
 * Каждая бизнес-операция — одна @Transactional граница: аренда, статус автомобиля и связи с опциями
 * сохраняются вместе или не сохраняются вовсе (при исключении выполняется rollback).
 */
@Service
public class RentalService {

    private final CarRentalRepository rentalRepository;
    private final CarRepository carRepository;
    private final CustomerRepository customerRepository;
    private final RentalOptionRepository optionRepository;
    private final FleetAvailabilityService fleetAvailabilityService;

    public RentalService(CarRentalRepository rentalRepository,
                         CarRepository carRepository,
                         CustomerRepository customerRepository,
                         RentalOptionRepository optionRepository,
                         FleetAvailabilityService fleetAvailabilityService) {
        this.rentalRepository = rentalRepository;
        this.carRepository = carRepository;
        this.customerRepository = customerRepository;
        this.optionRepository = optionRepository;
        this.fleetAvailabilityService = fleetAvailabilityService;
    }

    /**
     * Оформить аренду (требования 1–5 варианта 19).
     */
    @Transactional
    public RentalReceipt createRental(Long customerId, Long carId, LocalDate startDate,
                                      int days, Collection<Long> optionIds) {
        // 1. Срок и дата начала
        RentalPolicy.requireValidDays(days);
        if (startDate == null || startDate.isBefore(LocalDate.now())) {
            throw new BusinessRuleViolationException("Дата начала аренды не может быть в прошлом");
        }
        LocalDate endDate = startDate.plusDays(days);

        // 2. Участники операции
        CustomerEntity customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ResourceNotFoundException("Клиент", customerId));
        CarEntity car = carRepository.findByIdForUpdate(carId) // блокируем строку автомобиля
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль", carId));

        // 3. Требование 4: права действуют до конца аренды
        if (!customer.isLicenseValidOn(endDate)) {
            throw new BusinessRuleViolationException(
                    "Водительское удостоверение клиента %s действует до %s, а аренда заканчивается %s"
                            .formatted(customer.getFullName(), customer.getDriverLicenseValidUntil(), endDate));
        }

        // 4. Требования 2 и 3: автомобиль AVAILABLE и нет пересечений
        fleetAvailabilityService.assertCarAvailable(car, startDate, endDate);

        // 5. Опции (дубликаты id игнорируем)
        List<RentalOptionEntity> options = loadOptions(optionIds);

        // 6. Требования 1 и 5: цена, скидка, залог
        BigDecimal optionsPerDay = options.stream()
                .map(RentalOptionEntity::getPricePerDay)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        RentalPolicy.PriceBreakdown price = RentalPolicy.calculatePrice(car.getDailyRate(), days, optionsPerDay);

        CarRentalEntity rental = new CarRentalEntity(customer, car, startDate, days,
                price.basePrice(), price.discount(), price.optionsPrice(), car.getCategory().getDeposit());
        options.forEach(rental::addOption);

        // 7. Автомобиль занят — управляемая сущность, UPDATE выполнится при commit
        car.setStatus(CarStatus.RENTED);

        return toReceipt(rentalRepository.save(rental));
    }

    /**
     * Требование 6: возврат — аренда COMPLETED, автомобиль AVAILABLE (в одной транзакции).
     */
    @Transactional
    public RentalReceipt returnCar(Long rentalId) {
        CarRentalEntity rental = rentalRepository.findWithDetailsById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Аренда", rentalId));
        if (rental.getStatus() != RentalStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Аренда #" + rentalId + " уже завершена, повторный возврат невозможен");
        }
        CarEntity car = carRepository.findByIdForUpdate(rental.getCar().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль", rental.getCar().getId()));

        rental.complete();
        car.setStatus(CarStatus.AVAILABLE);
        return toReceipt(rental);
    }

    /**
     * Требование 7: при удалении аренды удаляются только строки связи car_rental_options,
     * а опции (справочник), клиент и автомобиль остаются. Активную аренду удалять нельзя.
     */
    @Transactional
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteRental(Long rentalId) {
        CarRentalEntity rental = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new ResourceNotFoundException("Аренда", rentalId));
        if (rental.getStatus() == RentalStatus.ACTIVE) {
            throw new BusinessRuleViolationException(
                    "Нельзя удалить активную аренду #" + rentalId + ": сначала оформите возврат");
        }
        rental.clearOptions();
        rentalRepository.delete(rental);
    }

    /** Активные аренды клиента (с деталями). */
    @Transactional(readOnly = true)
    public List<RentalReceipt> findActiveRentals(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Клиент", customerId);
        }
        return rentalRepository
                .findByCustomer_IdAndStatusOrderByStartDateAsc(customerId, RentalStatus.ACTIVE)
                .stream()
                .map(this::toReceipt)
                .toList();
    }

    @Transactional(readOnly = true)
    public RentalReceipt getRental(Long rentalId) {
        return rentalRepository.findWithDetailsById(rentalId)
                .map(this::toReceipt)
                .orElseThrow(() -> new ResourceNotFoundException("Аренда", rentalId));
    }

    /** Все аренды для административного/учебного списка REST API. */
    @Transactional(readOnly = true)
    public List<RentalReceipt> getAllRentals() {
        return rentalRepository.findAll().stream().map(this::toReceipt).toList();
    }

    private List<RentalOptionEntity> loadOptions(Collection<Long> optionIds) {
        if (optionIds == null || optionIds.isEmpty()) {
            return List.of();
        }
        Set<Long> uniqueIds = new LinkedHashSet<>(optionIds);
        List<RentalOptionEntity> options = optionRepository.findAllById(uniqueIds);
        if (options.size() != uniqueIds.size()) {
            Set<Long> missing = new LinkedHashSet<>(uniqueIds);
            options.forEach(o -> missing.remove(o.getId()));
            throw new ResourceNotFoundException("Опция", missing);
        }
        return options;
    }

    private RentalReceipt toReceipt(CarRentalEntity rental) {
        return new RentalReceipt(
                rental.getId(),
                rental.getCustomer().getFullName(),
                rental.getCar().getPlateNumber(),
                rental.getCar().getModel(),
                rental.getCar().getCategory(),
                rental.getStartDate(),
                rental.getEndDate(),
                rental.getDays(),
                rental.getBasePrice(),
                rental.getDiscount(),
                rental.getOptionsPrice(),
                rental.getTotalPrice(),
                rental.getDeposit(),
                rental.getStatus(),
                rental.getOptions().stream()
                        .map(RentalOptionEntity::getName)
                        .sorted(Comparator.naturalOrder())
                        .toList());
    }
}
