package com.carrental.repository;

import jakarta.persistence.LockModeType;
import com.carrental.entity.CarCategory;
import com.carrental.entity.CarEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CarRepository extends JpaRepository<CarEntity, Long> {

    /** Derived query: проверка уникальности номера. */
    boolean existsByPlateNumber(String plateNumber);

    /**
     * Бизнес-поиск: автомобили категории, которые свободны на период [startDate; endDate):
     * статус AVAILABLE и нет пересекающихся ACTIVE-аренд.
     */
    @Query("""
            select c from CarEntity c
            where c.category = :category
              and c.status = com.carrental.entity.CarStatus.AVAILABLE
              and not exists (
                    select r.id from CarRentalEntity r
                    where r.car = c
                      and r.status = com.carrental.entity.RentalStatus.ACTIVE
                      and r.startDate < :endDate
                      and r.endDate > :startDate)
            order by c.dailyRate, c.plateNumber
            """)
    List<CarEntity> findAvailableForPeriod(@Param("category") CarCategory category,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);

    /**
     * Загрузка автомобиля с блокировкой строки (SELECT ... FOR UPDATE): две одновременные аренды
     * одного автомобиля выстроятся в очередь, а не пройдут проверку доступности параллельно.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CarEntity c where c.id = :id")
    Optional<CarEntity> findByIdForUpdate(@Param("id") Long id);
}
