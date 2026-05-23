package com.mit.cms.detailed.controller;

import com.mit.cms.detailed.dto.CustomerDetailsRequest;
import com.mit.cms.detailed.dto.CustomerDetailsResponse;
import com.mit.cms.detailed.service.CustomerDetailsService;
import com.mit.cms.dto.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/detailed/customer-details")
@RequiredArgsConstructor
public class CustomerDetailsController {

    private final CustomerDetailsService service;

    @GetMapping
    public PagedResponse<CustomerDetailsResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "customerNumber") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return service.list(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public CustomerDetailsResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<CustomerDetailsResponse> create(@Valid @RequestBody CustomerDetailsRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public CustomerDetailsResponse update(@PathVariable Long id, @Valid @RequestBody CustomerDetailsRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
