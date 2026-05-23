package com.mit.cms.detailed.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "customer_address", indexes = {
        @Index(name = "idx_ca_customer", columnList = "customer_number"),
        @Index(name = "idx_ca_component", columnList = "address_component_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_number", nullable = false)
    private Long customerNumber;

    @Column(name = "address_component_type", nullable = false, length = 30)
    private String addressComponentType;

    @Column(name = "address_value", nullable = false, length = 200)
    private String addressValue;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
