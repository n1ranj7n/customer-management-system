package com.mit.cms.detailed.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_proof_of_id", indexes = {
        @Index(name = "idx_cp_customer", columnList = "customer_number"),
        @Index(name = "idx_cp_type", columnList = "proof_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerProofOfId {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_number", nullable = false)
    private Long customerNumber;

    @Column(name = "proof_type", nullable = false, length = 30)
    private String proofType;

    @Column(name = "proof_value", nullable = false, length = 120)
    private String proofValue;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
