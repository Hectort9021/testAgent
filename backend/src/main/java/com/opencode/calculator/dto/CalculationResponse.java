package com.opencode.calculator.dto;

import java.time.Instant;
import java.util.UUID;

public record CalculationResponse(UUID id, String expression, String operationType, Instant createdAt) {
}
