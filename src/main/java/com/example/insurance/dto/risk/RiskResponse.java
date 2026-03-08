package com.example.insurance.dto.risk;

import com.example.insurance.entity.enums.RiskStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RiskResponse(
        Long id,
        Long policyId,
        String riskType,
        RiskStatus status,
        String insuredAsset,
        String tenantReference,
        BigDecimal coverageAmount,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
