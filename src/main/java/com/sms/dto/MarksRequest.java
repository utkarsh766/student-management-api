package com.sms.dto;

import jakarta.validation.constraints.*;

public record MarksRequest(
        @NotNull(message = "studentId is required") Long studentId,

        @NotBlank(message = "Subject is required")
        @Size(max = 100, message = "Subject must be at most 100 characters") String subject,

        @NotNull(message = "Score is required")
        @Min(value = 0, message = "Score cannot be below 0")
        @Max(value = 100, message = "Score cannot be above 100") Integer score,

        @NotNull(message = "Semester is required")
        @Min(value = 1, message = "Semester must be between 1 and 12")
        @Max(value = 12, message = "Semester must be between 1 and 12") Integer semester) {
}
