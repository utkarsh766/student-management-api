package com.sms.dto;

/** attendancePercentage counts PRESENT and LATE as attended. */
public record AttendanceSummary(Long studentId, long totalDays, long presentDays, long lateDays,
                                long absentDays, double attendancePercentage) {
}
