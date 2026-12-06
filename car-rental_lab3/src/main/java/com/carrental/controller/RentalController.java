package com.carrental.controller;

import jakarta.validation.Valid;
import com.carrental.dto.request.CreateRentalRequest;
import com.carrental.dto.response.RentalResponse;
import com.carrental.mapper.RentalMapper;
import com.carrental.service.RentalReceipt;
import com.carrental.service.RentalService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;
    private final RentalMapper rentalMapper;

    public RentalController(RentalService rentalService, RentalMapper rentalMapper) {
        this.rentalService = rentalService;
        this.rentalMapper = rentalMapper;
    }

    @GetMapping
    public List<RentalResponse> findAll(@RequestParam(required = false) Long customerId) {
        List<RentalReceipt> rentals = customerId == null
                ? rentalService.getAllRentals()
                : rentalService.findActiveRentals(customerId);
        return rentals.stream().map(rentalMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public RentalResponse findById(@PathVariable Long id) {
        return rentalMapper.toResponse(rentalService.getRental(id));
    }

    @PostMapping
    public ResponseEntity<RentalResponse> create(@Valid @RequestBody CreateRentalRequest request) {
        RentalReceipt created = rentalService.createRental(request.customerId(), request.carId(),
                request.startDate(), request.days(), request.options() == null ? List.of()
                        : request.options().stream().map(option -> option.optionId()).toList());
        RentalResponse response = rentalMapper.toResponse(created);
        return ResponseEntity.created(URI.create("/api/rentals/" + response.id())).body(response);
    }

    @PutMapping("/{id}/return")
    public RentalResponse returnCar(@PathVariable Long id) {
        return rentalMapper.toResponse(rentalService.returnCar(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        rentalService.deleteRental(id);
        return ResponseEntity.noContent().build();
    }
}
