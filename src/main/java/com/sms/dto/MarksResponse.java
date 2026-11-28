package com.sms.dto;

public record MarksResponse(Long id, Long studentId, String studentName, String subject, int score, int semester) {
}
