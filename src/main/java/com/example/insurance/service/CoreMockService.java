package com.example.insurance.service;

import com.example.insurance.dto.core.CoreEventRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CoreMockService {

    public void logPolicyEvent(String event, Long policyId) {
        log.info("CORE notification attempt - event: {}, policyId: {}", event, policyId);
    }

    public void logRiskEvent(String event, Long riskId, Long policyId) {
        log.info("CORE notification attempt - event: {}, riskId: {}, policyId: {}", event, riskId, policyId);
    }

    public void logInboundEvent(CoreEventRequest request) {
        log.info("CORE mock endpoint called - evento: {}, polizaId: {}", request.evento(), request.polizaId());
    }
}
