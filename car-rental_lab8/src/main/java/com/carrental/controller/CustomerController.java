package com.carrental.controller;

import jakarta.validation.Valid;
import com.carrental.dto.request.CreateCustomerRequest;
import com.carrental.dto.response.CustomerResponse;
import com.carrental.mapper.CustomerMapper;
import com.carrental.service.CatalogService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CatalogService catalogService;
    private final CustomerMapper customerMapper;

    public CustomerController(CatalogService catalogService, CustomerMapper customerMapper) {
        this.catalogService = catalogService;
        this.customerMapper = customerMapper;
    }

    @GetMapping
    public List<CustomerResponse> findAll() {
        return catalogService.getAllCustomers().stream().map(customerMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    public CustomerResponse findById(@PathVariable Long id) {
        return customerMapper.toResponse(catalogService.getCustomer(id));
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(@Valid @RequestBody CreateCustomerRequest request) {
        CustomerResponse response = customerMapper.toResponse(
                catalogService.registerCustomer(customerMapper.toEntity(request)));
        return ResponseEntity.created(URI.create("/api/customers/" + response.id())).body(response);
    }
}
