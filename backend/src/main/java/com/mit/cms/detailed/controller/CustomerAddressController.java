package com.mit.cms.detailed.controller;

import com.mit.cms.detailed.entity.CustomerAddress;
import com.mit.cms.detailed.service.CustomerAddressService;
import com.mit.cms.dto.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/detailed/customer-address")
@RequiredArgsConstructor
public class CustomerAddressController {

    private final CustomerAddressService service;

    @GetMapping
    public PagedResponse<CustomerAddress> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return service.list(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public CustomerAddress get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/by-customer/{customerNumber}")
    public List<CustomerAddress> byCustomer(@PathVariable Long customerNumber) {
        return service.findByCustomer(customerNumber);
    }

    @PostMapping
    public ResponseEntity<CustomerAddress> create(@Valid @RequestBody CustomerAddress e) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(e));
    }

    @PutMapping("/{id}")
    public CustomerAddress update(@PathVariable Long id, @Valid @RequestBody CustomerAddress e) {
        return service.update(id, e);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
