package com.opencode.calculator.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CalculationRequest(
        @NotBlank @Size(max = 255) String expression,
        @NotBlank @Size(max = 50) String operationType) {
}
