package com.carrental.service;

import com.carrental.entity.CarCategory;
import com.carrental.entity.CarEntity;
import com.carrental.entity.CarStatus;
import com.carrental.entity.CustomerEntity;
import com.carrental.entity.RentalOptionEntity;
import com.carrental.exception.BusinessRuleViolationException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.repository.CarRepository;
import com.carrental.repository.CustomerRepository;
import com.carrental.repository.RentalOptionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Справочники: клиенты, автомобили, опции. Бизнес-проверки (уникальность, обязательность)
 * выполняются здесь до сохранения; UNIQUE/NOT NULL в БД их дополняют, но не заменяют.
 */
@Service
public class CatalogService {

    private final CustomerRepository customerRepository;
    private final CarRepository carRepository;
    private final RentalOptionRepository optionRepository;

    public CatalogService(CustomerRepository customerRepository,
                          CarRepository carRepository,
                          RentalOptionRepository optionRepository) {
        this.customerRepository = customerRepository;
        this.carRepository = carRepository;
        this.optionRepository = optionRepository;
    }

    @Transactional
    public CustomerEntity registerCustomer(String fullName, String email,
                                           String driverLicenseNumber, LocalDate licenseValidUntil) {
        requireText(fullName, "ФИО");
        requireText(email, "Email");
        requireText(driverLicenseNumber, "Номер водительского удостоверения");
        if (licenseValidUntil == null) {
            throw new BusinessRuleViolationException("Срок действия водительского удостоверения обязателен");
        }
        if (customerRepository.existsByEmail(email)) {
            throw new BusinessRuleViolationException("Клиент с email " + email + " уже зарегистрирован");
        }
        return customerRepository.save(new CustomerEntity(fullName, email, driverLicenseNumber, licenseValidUntil));
    }

    @Transactional
    public CarEntity addCar(String plateNumber, String model, CarCategory category, BigDecimal dailyRate) {
        requireText(plateNumber, "Номер автомобиля");
        requireText(model, "Модель");
        if (category == null) {
            throw new BusinessRuleViolationException("Категория автомобиля обязательна");
        }
        if (dailyRate == null || dailyRate.signum() <= 0) {
            throw new BusinessRuleViolationException("Дневной тариф должен быть положительным");
        }
        if (carRepository.existsByPlateNumber(plateNumber)) {
            throw new BusinessRuleViolationException("Автомобиль с номером " + plateNumber + " уже есть в парке");
        }
        return carRepository.save(new CarEntity(plateNumber, model, category, dailyRate));
    }

    @Transactional
    public RentalOptionEntity addOption(String name, BigDecimal pricePerDay) {
        requireText(name, "Название опции");
        if (pricePerDay == null || pricePerDay.signum() < 0) {
            throw new BusinessRuleViolationException("Цена опции за день не может быть отрицательной");
        }
        if (optionRepository.existsByName(name)) {
            throw new BusinessRuleViolationException("Опция «" + name + "» уже существует");
        }
        return optionRepository.save(new RentalOptionEntity(name, pricePerDay));
    }

    /**
     * Ручная смена статуса (например, отправить автомобиль на обслуживание).
     * Статус RENTED выставляется только арендой, а арендованный автомобиль вручную менять нельзя.
     */
    @Transactional
    public CarEntity changeCarStatus(Long carId, CarStatus newStatus) {
        CarEntity car = carRepository.findById(carId)
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль", carId));
        if (newStatus == CarStatus.RENTED) {
            throw new BusinessRuleViolationException("Статус RENTED устанавливается только при оформлении аренды");
        }
        if (car.getStatus() == CarStatus.RENTED) {
            throw new BusinessRuleViolationException(
                    "Автомобиль " + car.getPlateNumber() + " сейчас в аренде, сначала оформите возврат");
        }
        car.setStatus(newStatus); // изменение управляемой сущности: UPDATE выполнится при commit
        return car;
    }

    @Transactional(readOnly = true)
    public List<CarEntity> getAllCars() {
        return carRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<RentalOptionEntity> getAllOptions() {
        return optionRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<CustomerEntity> getAllCustomers() {
        return customerRepository.findAll();
    }

    private static void requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleViolationException(fieldName + " обязательно");
        }
    }
}
