package com.example.insurance.dto.policy;

import com.example.insurance.entity.enums.PolicyStatus;
import com.example.insurance.entity.enums.PolicyType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PolicyResponse(
        Long id,
        String policyNumber,
        PolicyType policyType,
        PolicyStatus status,
        BigDecimal monthlyRentValue,
        BigDecimal premium,
        Integer durationMonths,
        LocalDate startDate,
        LocalDate endDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
