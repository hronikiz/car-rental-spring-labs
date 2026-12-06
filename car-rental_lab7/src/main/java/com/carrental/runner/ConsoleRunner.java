package com.carrental.runner;

import com.carrental.entity.CarCategory;
import com.carrental.entity.CarEntity;
import com.carrental.entity.CarStatus;
import com.carrental.entity.CustomerEntity;
import com.carrental.entity.RentalOptionEntity;
import com.carrental.exception.BusinessRuleViolationException;
import com.carrental.exception.ResourceNotFoundException;
import com.carrental.service.CatalogService;
import com.carrental.service.FleetAvailabilityService;
import com.carrental.service.RentalReceipt;
import com.carrental.service.RentalService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Демонстрация сценариев варианта 19. Здесь нет бизнес-правил и нет обращений к repository:
 * runner только вызывает сервисы и печатает результат.
 * Отключается свойством app.console-runner.enabled=false.
 */
@Component
@ConditionalOnProperty(name = "app.console-runner.enabled", havingValue = "true", matchIfMissing = true)
public class ConsoleRunner implements CommandLineRunner {

    private final CatalogService catalogService;
    private final RentalService rentalService;
    private final FleetAvailabilityService fleetAvailabilityService;

    public ConsoleRunner(CatalogService catalogService,
                         RentalService rentalService,
                         FleetAvailabilityService fleetAvailabilityService) {
        this.catalogService = catalogService;
        this.rentalService = rentalService;
        this.fleetAvailabilityService = fleetAvailabilityService;
    }

    @Override
    public void run(String... args) {
        LocalDate today = LocalDate.now();
        LocalDate start = today.plusDays(1);

        // ---------------------------------------------------------------
        section("Сценарий 1. Создаём клиентов, автомобили и опции");
        CustomerEntity ion = catalogService.registerCustomer(
                "Ion Popescu", "ion.popescu@example.com", "B1234567", today.plusYears(3));
        CustomerEntity maria = catalogService.registerCustomer(
                "Maria Rusu", "maria.rusu@example.com", "B7654321", today.plusDays(10));

        CarEntity logan = catalogService.addCar("ABC 101", "Dacia Logan", CarCategory.ECONOMY, new BigDecimal("25.00"));
        CarEntity clio = catalogService.addCar("ABC 102", "Renault Clio", CarCategory.ECONOMY, new BigDecimal("28.00"));
        CarEntity polo = catalogService.addCar("ABC 103", "Volkswagen Polo", CarCategory.ECONOMY, new BigDecimal("27.00"));
        CarEntity octavia = catalogService.addCar("ABC 201", "Skoda Octavia", CarCategory.COMFORT, new BigDecimal("45.00"));
        CarEntity bmw = catalogService.addCar("ABC 301", "BMW 5 Series", CarCategory.PREMIUM, new BigDecimal("110.00"));
        catalogService.changeCarStatus(polo.getId(), CarStatus.MAINTENANCE);

        RentalOptionEntity gps = catalogService.addOption("GPS", new BigDecimal("3.00"));
        RentalOptionEntity childSeat = catalogService.addOption("Детское кресло", new BigDecimal("2.50"));
        catalogService.addOption("Второй водитель", new BigDecimal("5.00"));

        System.out.println("Клиенты:");
        catalogService.getAllCustomers().forEach(c -> System.out.printf(
                "  #%d %s, права до %s%n", c.getId(), c.getFullName(), c.getDriverLicenseValidUntil()));
        System.out.println("Автопарк:");
        catalogService.getAllCars().forEach(this::printCar);
        System.out.println("Опции:");
        catalogService.getAllOptions().forEach(this::printOption);

        // ---------------------------------------------------------------
        section("Сценарий 2. Короткая (3 дня) и длинная (15 дней, скидка 12%) аренда");
        RentalReceipt shortRental = rentalService.createRental(
                ion.getId(), logan.getId(), start, 3, List.of(gps.getId()));
        printReceipt("Короткая аренда оформлена:", shortRental);

        RentalReceipt longRental = rentalService.createRental(
                ion.getId(), octavia.getId(), start, 15, List.of(gps.getId(), childSeat.getId()));
        printReceipt("Длинная аренда оформлена:", longRental);

        // ---------------------------------------------------------------
        section("Сценарий 3. Ошибочные попытки аренды (ожидаем отказ)");
        expectFailure("3.1 Арендовать уже занятый автомобиль ABC 101 на те же даты",
                () -> rentalService.createRental(maria.getId(), logan.getId(), start, 3, List.of()));
        expectFailure("3.2 Арендовать автомобиль ABC 103, который на обслуживании",
                () -> rentalService.createRental(maria.getId(), polo.getId(), start, 3, List.of()));
        expectFailure("3.3 Права клиента заканчиваются раньше конца аренды (15 дней)",
                () -> rentalService.createRental(maria.getId(), bmw.getId(), start, 15, List.of()));
        expectFailure("3.4 Срок аренды 61 день (допустимо 1–60)",
                () -> rentalService.createRental(ion.getId(), bmw.getId(), start, 61, List.of()));
        System.out.println("Свободные ECONOMY-автомобили на этот период (после отказов ничего не изменилось):");
        fleetAvailabilityService.findAvailableCars(CarCategory.ECONOMY, start, 3).forEach(this::printCar);

        // ---------------------------------------------------------------
        section("Сценарий 4. Возврат автомобиля и повторная проверка доступности");
        RentalReceipt returned = rentalService.returnCar(shortRental.rentalId());
        printReceipt("Возврат оформлен:", returned);
        expectFailure("4.1 Повторный возврат той же аренды",
                () -> rentalService.returnCar(shortRental.rentalId()));

        System.out.println("Свободные ECONOMY-автомобили на тот же период после возврата:");
        fleetAvailabilityService.findAvailableCars(CarCategory.ECONOMY, start, 3).forEach(this::printCar);

        System.out.println("Активные аренды клиента " + ion.getFullName() + ":");
        rentalService.findActiveRentals(ion.getId()).forEach(r -> System.out.printf(
                "  аренда #%d: %s (%s), %s — %s, статус %s%n",
                r.rentalId(), r.carPlate(), r.carModel(), r.startDate(), r.endDate(), r.status()));

        // ---------------------------------------------------------------
        section("Сценарий 5. Удаление завершённой аренды не удаляет опции");
        expectFailure("5.1 Удалить активную аренду #" + longRental.rentalId(),
                () -> rentalService.deleteRental(longRental.rentalId()));
        rentalService.deleteRental(shortRental.rentalId());
        System.out.println("Завершённая аренда #" + shortRental.rentalId() + " удалена. Опции в справочнике:");
        catalogService.getAllOptions().forEach(this::printOption);

        section("Готово");
    }

    // ----------------------- вывод -----------------------

    private void section(String title) {
        System.out.println();
        System.out.println("=".repeat(78));
        System.out.println(title);
        System.out.println("=".repeat(78));
    }

    private void expectFailure(String title, Runnable action) {
        System.out.println(title);
        try {
            action.run();
            System.out.println("  !!! Операция неожиданно выполнилась");
        } catch (BusinessRuleViolationException | ResourceNotFoundException e) {
            System.out.println("  ✗ Отказ (ожидаемо): " + e.getMessage());
        }
    }

    private void printCar(CarEntity car) {
        System.out.printf("  #%d %s %-16s %-8s %7s/день  %s%n",
                car.getId(), car.getPlateNumber(), car.getModel(), car.getCategory(),
                car.getDailyRate(), car.getStatus());
    }

    private void printOption(RentalOptionEntity option) {
        System.out.printf("  #%d %-16s %s/день%n", option.getId(), option.getName(), option.getPricePerDay());
    }

    private void printReceipt(String title, RentalReceipt r) {
        System.out.println(title);
        System.out.printf("  Аренда #%d [%s]: %s%n", r.rentalId(), r.status(), r.customerName());
        System.out.printf("  Автомобиль: %s %s (%s)%n", r.carPlate(), r.carModel(), r.category());
        System.out.printf("  Период: %s — %s (%d дн.)%n", r.startDate(), r.endDate(), r.days());
        System.out.printf("  Базовая стоимость: %s, скидка: %s, опции: %s, ИТОГО: %s%n",
                r.basePrice(), r.discount(), r.optionsPrice(), r.totalPrice());
        System.out.printf("  Залог: %s, опции: %s%n", r.deposit(), r.options());
    }
}
