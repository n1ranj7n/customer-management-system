package com.mit.cms.detailed.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "customer_identification", indexes = {
        @Index(name = "idx_ci_customer", columnList = "customer_number"),
        @Index(name = "idx_ci_type", columnList = "identification_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerIdentification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_number", nullable = false)
    private Long customerNumber;

    @Column(name = "identification_type", nullable = false, length = 30)
    private String identificationType;

    @Column(name = "identification_item", nullable = false, length = 120)
    private String identificationItem;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
