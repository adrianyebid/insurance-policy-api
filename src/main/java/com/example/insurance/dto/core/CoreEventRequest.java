package com.example.insurance.dto.core;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CoreEventRequest(
        @NotBlank(message = "evento is required")
        String evento,
        @NotNull(message = "polizaId is required")
        Long polizaId
) {
}
