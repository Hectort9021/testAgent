package com.opencode.calculator.dto;

import java.util.UUID;

public record UserResponse(UUID id, String email, String name, String username, String role) {
}
