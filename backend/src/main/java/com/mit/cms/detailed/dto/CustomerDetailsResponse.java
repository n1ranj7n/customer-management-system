package com.mit.cms.detailed.dto;

import com.mit.cms.detailed.entity.CustomerDetails;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomerDetailsResponse {
    private Long customerNumber;
    private String customerType;
    private String fullName;
    private String gender;
    private LocalDate dob;
    private String status;
    private String email;
    private String mobileNumber;
    private String countryOfOrigin;
    private String preferredLanguage;
    private LocalDateTime createdAt;

    public static CustomerDetailsResponse from(CustomerDetails e) {
        return CustomerDetailsResponse.builder()
                .customerNumber(e.getCustomerNumber())
                .customerType(e.getCustomerType())
                .fullName(e.getFullName())
                .gender(e.getGender())
                .dob(e.getDob())
                .status(e.getStatus())
                .email(e.getEmail())
                .mobileNumber(e.getMobileNumber())
                .countryOfOrigin(e.getCountryOfOrigin())
                .preferredLanguage(e.getPreferredLanguage())
                .createdAt(e.getCreatedAt())
                .build();
    }
}
