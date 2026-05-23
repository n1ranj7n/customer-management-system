package com.mit.cms.detailed.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "customer_name", indexes = {
        @Index(name = "idx_cn_customer", columnList = "customer_number"),
        @Index(name = "idx_cn_component", columnList = "name_component_type")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerName {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_number", nullable = false)
    private Long customerNumber;

    @Column(name = "name_component_type", nullable = false, length = 30)
    private String nameComponentType;

    @Column(name = "name_value", nullable = false, length = 80)
    private String nameValue;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
