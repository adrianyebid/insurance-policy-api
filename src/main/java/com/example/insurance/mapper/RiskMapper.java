package com.example.insurance.mapper;

import com.example.insurance.dto.risk.RiskResponse;
import com.example.insurance.entity.Risk;

public final class RiskMapper {

    private RiskMapper() {
    }

    public static RiskResponse toResponse(Risk risk) {
        return new RiskResponse(
                risk.getId(),
                risk.getPolicy().getId(),
                risk.getRiskType(),
                risk.getStatus(),
                risk.getInsuredAsset(),
                risk.getTenantReference(),
                risk.getCoverageAmount(),
                risk.getCreatedAt(),
                risk.getUpdatedAt()
        );
    }
}
