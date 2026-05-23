package com.mit.cms.detailed.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "customer_details", indexes = {
        @Index(name = "idx_cd_type", columnList = "customer_type"),
        @Index(name = "idx_cd_status", columnList = "status"),
        @Index(name = "idx_cd_country", columnList = "country_of_origin"),
        @Index(name = "idx_cd_full_name", columnList = "full_name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_number")
    private Long customerNumber;

    @Column(name = "customer_type", length = 50)
    private String customerType;

    @Column(name = "full_name", nullable = false, length = 60)
    private String fullName;

    @Column(name = "gender", length = 20)
    private String gender;

    @Column(name = "dob")
    private LocalDate dob;

    @Column(name = "status", length = 20)
    private String status;

    @Column(name = "email", length = 120)
    private String email;

    @Column(name = "mobile_number", length = 30)
    private String mobileNumber;

    @Column(name = "country_of_origin", length = 60)
    private String countryOfOrigin;

    @Column(name = "preferred_language", length = 40)
    private String preferredLanguage;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) createdAt = LocalDateTime.now();
    }
}
