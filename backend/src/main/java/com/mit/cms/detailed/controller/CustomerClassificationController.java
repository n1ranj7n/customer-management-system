package com.mit.cms.detailed.controller;

import com.mit.cms.detailed.entity.CustomerClassification;
import com.mit.cms.detailed.service.CustomerClassificationService;
import com.mit.cms.dto.PagedResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/detailed/customer-classification")
@RequiredArgsConstructor
public class CustomerClassificationController {

    private final CustomerClassificationService service;

    @GetMapping
    public PagedResponse<CustomerClassification> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "classificationId") String sortBy,
            @RequestParam(defaultValue = "asc") String direction) {
        return service.list(page, size, sortBy, direction);
    }

    @GetMapping("/{id}")
    public CustomerClassification get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<CustomerClassification> create(@Valid @RequestBody CustomerClassification e) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(e));
    }

    @PutMapping("/{id}")
    public CustomerClassification update(@PathVariable Long id, @Valid @RequestBody CustomerClassification e) {
        return service.update(id, e);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
