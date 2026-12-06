package com.carrental.repository;

import com.carrental.entity.RentalOptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalOptionRepository extends JpaRepository<RentalOptionEntity, Long> {

    boolean existsByName(String name);
}
