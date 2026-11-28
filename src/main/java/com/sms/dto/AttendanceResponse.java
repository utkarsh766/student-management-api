package com.sms.dto;

import com.sms.entity.AttendanceStatus;

import java.time.LocalDate;

public record AttendanceResponse(Long id, Long studentId, String studentName,
                                 LocalDate attendanceDate, AttendanceStatus status) {
}
