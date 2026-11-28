package com.sms.dto;

public record LoginResponse(String token, String tokenType, String username, String role, long expiresInMs) {
}
