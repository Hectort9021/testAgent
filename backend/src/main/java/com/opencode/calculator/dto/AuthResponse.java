package com.opencode.calculator.dto;

public record AuthResponse(String token, String tokenType, UserResponse user) {
}
