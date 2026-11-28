package com.sms.dto;

import java.time.LocalDate;

public record StudentResponse(Long id, String name, String email, String mobile, String gender,
                              String address, Long courseId, String courseName, LocalDate admissionDate) {
}
