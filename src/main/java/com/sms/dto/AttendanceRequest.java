package com.sms.dto;

import com.sms.entity.AttendanceStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;

import java.time.LocalDate;

public record AttendanceRequest(
        @NotNull(message = "studentId is required") Long studentId,

        @NotNull(message = "Attendance date is required (yyyy-MM-dd)")
        @PastOrPresent(message = "Attendance date cannot be in the future") LocalDate attendanceDate,

        @NotNull(message = "Status is required (PRESENT, ABSENT or LATE)") AttendanceStatus status) {
}
