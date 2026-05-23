package com.mit.cms.detailed.controller;

import com.mit.cms.detailed.entity.CustomerIdentification;
import com.mit.cms.detailed.service.CustomerIdentificationService;
import com.mit.cms.dto.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/detailed/customer-identification")
@RequiredArgsConstructor
public class CustomerIdentificationController {

    private final CustomerIdentificationService service;

    @GetMapping
    public PagedResponse<CustomerIdentification> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return service.list(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public CustomerIdentification get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/by-customer/{customerNumber}")
    public List<CustomerIdentification> byCustomer(@PathVariable Long customerNumber) {
        return service.findByCustomer(customerNumber);
    }

    @PostMapping
    public ResponseEntity<CustomerIdentification> create(@Valid @RequestBody CustomerIdentification e) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(e));
    }

    @PutMapping("/{id}")
    public CustomerIdentification update(@PathVariable Long id, @Valid @RequestBody CustomerIdentification e) {
        return service.update(id, e);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
