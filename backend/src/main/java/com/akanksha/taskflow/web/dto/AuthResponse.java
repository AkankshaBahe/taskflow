package com.akanksha.taskflow.web.dto;

public record AuthResponse(String token, long expiresInSeconds, UserResponse user) {
}
