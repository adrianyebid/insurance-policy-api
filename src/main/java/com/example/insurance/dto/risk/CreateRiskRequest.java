package com.example.insurance.dto.risk;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CreateRiskRequest(
        @NotBlank(message = "riskType is required")
        String riskType,
        @NotBlank(message = "insuredAsset is required")
        String insuredAsset,
        @NotBlank(message = "tenantReference is required")
        String tenantReference,
        @NotNull(message = "coverageAmount is required")
        @DecimalMin(value = "0.01", message = "coverageAmount must be greater than 0")
        BigDecimal coverageAmount
) {
}
