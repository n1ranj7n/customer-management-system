package com.mit.cms.detailed.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_classification", indexes = {
        @Index(name = "idx_cc_type", columnList = "classification_type"),
        @Index(name = "idx_cc_type_value", columnList = "classification_type, classification_value")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerClassification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "classification_id")
    private Long classificationId;

    @Column(name = "classification_type", nullable = false, length = 50)
    private String classificationType;

    @Column(name = "classification_value", nullable = false, length = 80)
    private String classificationValue;

    @Column(name = "effective_date")
    private LocalDate effectiveDate;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
