package com.mit.cms.detailed.controller;

import com.mit.cms.detailed.service.DetailedCustomerGeneratorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Coherent bulk-generator endpoint for the detailed customer model.
 */
@RestController
@RequestMapping("/api/detailed")
@RequiredArgsConstructor
public class DetailedGenerateController {

    private final DetailedCustomerGeneratorService generator;

    @PostMapping("/generate")
    public ResponseEntity<Map<String, Object>> generate(@RequestParam(defaultValue = "500") int count) {
        int created = generator.generate(count);
        return ResponseEntity.ok(Map.of(
                "requested", count,
                "created", created,
                "message", "Generated " + created + " coherent detailed customers"
        ));
    }
}
