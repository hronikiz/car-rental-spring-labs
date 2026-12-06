package com.carrental.service;

import com.carrental.entity.CarCategory;
import com.carrental.entity.CarEntity;
import com.carrental.entity.CarRentalEntity;
import com.carrental.entity.CarStatus;
import com.carrental.entity.RentalStatus;
import com.carrental.exception.BusinessRuleViolationException;
import com.carrental.repository.CarRentalRepository;
import com.carrental.repository.CarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Доступность автопарка: можно ли арендовать автомобиль на период и какие автомобили свободны.
 */
@Service
public class FleetAvailabilityService {

    private final CarRepository carRepository;
    private final CarRentalRepository rentalRepository;

    public FleetAvailabilityService(CarRepository carRepository, CarRentalRepository rentalRepository) {
        this.carRepository = carRepository;
        this.rentalRepository = rentalRepository;
    }

    /** Свободные автомобили категории на период, начинающийся в startDate и длящийся days дней. */
    @Transactional(readOnly = true)
    public List<CarEntity> findAvailableCars(CarCategory category, LocalDate startDate, int days) {
        RentalPolicy.requireValidDays(days);
        return carRepository.findAvailableForPeriod(category, startDate, startDate.plusDays(days));
    }

    /**
     * Требования 2 и 3: автомобиль должен быть AVAILABLE и не иметь пересекающихся ACTIVE-аренд.
     * Вызывается только из чужой транзакции (MANDATORY): проверка и оформление аренды должны
     * выполняться атомарно, иначе между ними можно «пропустить» параллельную аренду.
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public void assertCarAvailable(CarEntity car, LocalDate startDate, LocalDate endDate) {
        List<CarRentalEntity> overlapping =
                rentalRepository.findOverlapping(car.getId(), RentalStatus.ACTIVE, startDate, endDate);
        if (!overlapping.isEmpty()) {
            CarRentalEntity busy = overlapping.get(0);
            throw new BusinessRuleViolationException(
                    "Автомобиль %s уже арендован на период %s — %s (аренда #%d), запрошено %s — %s"
                            .formatted(car.getPlateNumber(), busy.getStartDate(), busy.getEndDate(),
                                    busy.getId(), startDate, endDate));
        }
        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessRuleViolationException(
                    "Автомобиль %s недоступен для аренды: статус %s"
                            .formatted(car.getPlateNumber(), car.getStatus()));
        }
    }
}
