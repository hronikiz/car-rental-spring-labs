package com.carrental.controller;

import jakarta.validation.Valid;
import com.carrental.dto.request.CreateCarRequest;
import com.carrental.dto.response.CarResponse;
import com.carrental.entity.CarCategory;
import com.carrental.entity.CarStatus;
import com.carrental.mapper.CarMapper;
import com.carrental.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CatalogService catalogService;
    private final CarMapper carMapper;

    public CarController(CatalogService catalogService, CarMapper carMapper) {
        this.catalogService = catalogService;
        this.carMapper = carMapper;
    }

    @GetMapping
    public List<CarResponse> findAll(@RequestParam(required = false) CarCategory category,
                                     @RequestParam(required = false) CarStatus status) {
        return catalogService.findCars(category, status).stream().map(carMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CarResponse findById(@PathVariable Long id) {
        return carMapper.toResponse(catalogService.getCar(id));
    }

    @PostMapping
    public ResponseEntity<CarResponse> create(@Valid @RequestBody CreateCarRequest request) {
        CarResponse response = carMapper.toResponse(catalogService.addCar(carMapper.toEntity(request)));
        return ResponseEntity.created(URI.create("/api/cars/" + response.id())).body(response);
    }
}
