package com.carrental.repository;

import com.carrental.entity.CarRentalEntity;
import com.carrental.entity.RentalStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CarRentalRepository extends JpaRepository<CarRentalEntity, Long> {

    @Override
    @EntityGraph(attributePaths = {"customer", "car", "options"})
    List<CarRentalEntity> findAll();

    /**
     * Derived query: активные (или иные по статусу) аренды клиента.
     * EntityGraph сразу подгружает клиента, автомобиль и опции — без N+1 и LazyInitializationException.
     */
    @EntityGraph(attributePaths = {"customer", "car", "options"})
    List<CarRentalEntity> findByCustomer_IdAndStatusOrderByStartDateAsc(Long customerId, RentalStatus status);

    @EntityGraph(attributePaths = {"customer", "car", "options"})
    Optional<CarRentalEntity> findWithDetailsById(Long id);

    /**
     * Аренды автомобиля данного статуса, пересекающиеся с периодом [startDate; endDate).
     * Два полуинтервала пересекаются, когда начало каждого раньше конца другого.
     */
    @Query("""
            select r from CarRentalEntity r
            where r.car.id = :carId
              and r.status = :status
              and r.startDate < :endDate
              and r.endDate > :startDate
            order by r.startDate
            """)
    List<CarRentalEntity> findOverlapping(@Param("carId") Long carId,
                                          @Param("status") RentalStatus status,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);
}
