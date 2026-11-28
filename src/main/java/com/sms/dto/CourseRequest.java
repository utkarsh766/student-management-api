package com.sms.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CourseRequest(
        @NotBlank(message = "Course name is required")
        @Size(max = 100, message = "Course name must be at most 100 characters") String courseName,

        @Size(max = 50, message = "Duration must be at most 50 characters") String duration,

        @NotNull(message = "Fees are required")
        @DecimalMin(value = "0.0", message = "Fees cannot be negative") BigDecimal fees) {
}
