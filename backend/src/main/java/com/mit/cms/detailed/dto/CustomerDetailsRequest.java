package com.mit.cms.detailed.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class CustomerDetailsRequest {

    @Size(max = 50)
    private String customerType;

    @NotBlank(message = "Full name is required")
    @Size(min = 3, max = 60, message = "Full name must be between 3 and 60 characters")
    private String fullName;

    @Size(max = 20)
    private String gender;

    @Past(message = "Date of birth must be in the past")
    private LocalDate dob;

    @Size(max = 20)
    private String status;

    @Email(message = "Email must be valid")
    @Size(max = 120)
    private String email;

    @Size(max = 30)
    private String mobileNumber;

    @Size(max = 60)
    private String countryOfOrigin;

    @Size(max = 40)
    private String preferredLanguage;
}
