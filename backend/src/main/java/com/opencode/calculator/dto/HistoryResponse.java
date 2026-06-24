package com.opencode.calculator.dto;

import java.time.Instant;
import java.util.UUID;

public record HistoryResponse(UUID id, UUID userId, String email, String expression, String operationType, Instant createdAt) {
}
