package com.example.insurance.service;

import com.example.insurance.dto.risk.RiskResponse;
import com.example.insurance.entity.Risk;
import com.example.insurance.entity.enums.RiskStatus;
import com.example.insurance.exception.ResourceNotFoundException;
import com.example.insurance.mapper.RiskMapper;
import com.example.insurance.repository.RiskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RiskService {

    private final RiskRepository riskRepository;
    private final CoreMockService coreMockService;

    @Transactional
    public RiskResponse cancelRisk(Long riskId) {
        Risk risk = riskRepository.findById(riskId)
                .orElseThrow(() -> new ResourceNotFoundException("Risk not found with id " + riskId));

        risk.setStatus(RiskStatus.CANCELADO);
        Risk savedRisk = riskRepository.save(risk);

        coreMockService.logRiskEvent("CANCELACION_RIESGO", savedRisk.getId(), savedRisk.getPolicy().getId());

        return RiskMapper.toResponse(savedRisk);
    }
}
