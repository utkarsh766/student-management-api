package com.sms.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record StudentRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 100, message = "Name must be at most 100 characters") String name,

        @NotBlank(message = "Email is required")
        @Email(message = "Email is not valid")
        @Size(max = 120, message = "Email must be at most 120 characters") String email,

        @Pattern(regexp = "^[6-9][0-9]{9}$", message = "Mobile must be a valid 10-digit Indian number") String mobile,

        @Pattern(regexp = "^(?i)(Male|Female|Other)$", message = "Gender must be Male, Female or Other") String gender,

        @Size(max = 255, message = "Address must be at most 255 characters") String address,

        @NotNull(message = "courseId is required") Long courseId,

        @NotNull(message = "Admission date is required (yyyy-MM-dd)")
        @PastOrPresent(message = "Admission date cannot be in the future") LocalDate admissionDate) {
}
