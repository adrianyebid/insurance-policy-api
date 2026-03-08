package com.example.insurance.mapper;

import com.example.insurance.dto.policy.PolicyResponse;
import com.example.insurance.entity.Policy;

public final class PolicyMapper {

    private PolicyMapper() {
    }

    public static PolicyResponse toResponse(Policy policy) {
        return new PolicyResponse(
                policy.getId(),
                policy.getPolicyNumber(),
                policy.getPolicyType(),
                policy.getStatus(),
                policy.getMonthlyRentValue(),
                policy.getPremium(),
                policy.getDurationMonths(),
                policy.getStartDate(),
                policy.getEndDate(),
                policy.getCreatedAt(),
                policy.getUpdatedAt()
        );
    }
}
