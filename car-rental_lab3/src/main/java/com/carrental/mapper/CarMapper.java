package com.carrental.mapper;

import com.carrental.dto.response.CarResponse;
import com.carrental.dto.request.CreateCarRequest;
import com.carrental.entity.CarEntity;
import org.springframework.stereotype.Component;

@Component
public class CarMapper {

    public CarEntity toEntity(CreateCarRequest request) {
        return new CarEntity(request.plateNumber(), request.model(), request.category(), request.dailyRate());
    }

    public CarResponse toResponse(CarEntity car) {
        return new CarResponse(car.getId(), car.getPlateNumber(), car.getModel(), car.getCategory(),
                car.getDailyRate(), car.getStatus());
    }
}
