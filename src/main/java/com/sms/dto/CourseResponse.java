package com.sms.dto;

import java.math.BigDecimal;

public record CourseResponse(Long id, String courseName, String duration, BigDecimal fees) {
}
