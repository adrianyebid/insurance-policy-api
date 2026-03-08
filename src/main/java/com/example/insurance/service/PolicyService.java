package com.example.insurance.service;

import com.example.insurance.config.AppProperties;
import com.example.insurance.dto.policy.PolicyResponse;
import com.example.insurance.dto.risk.CreateRiskRequest;
import com.example.insurance.dto.risk.RiskResponse;
import com.example.insurance.entity.Policy;
import com.example.insurance.entity.Risk;
import com.example.insurance.entity.enums.PolicyStatus;
import com.example.insurance.entity.enums.PolicyType;
import com.example.insurance.entity.enums.RiskStatus;
import com.example.insurance.exception.BusinessException;
import com.example.insurance.exception.ResourceNotFoundException;
import com.example.insurance.mapper.PolicyMapper;
import com.example.insurance.mapper.RiskMapper;
import com.example.insurance.repository.PolicyRepository;
import com.example.insurance.repository.RiskRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PolicyService {

    private final PolicyRepository policyRepository;
    private final RiskRepository riskRepository;
    private final CoreMockService coreMockService;
    private final AppProperties appProperties;

    public List<PolicyResponse> listPolicies(PolicyType tipo, PolicyStatus estado) {
        Specification<Policy> spec = Specification.where(null);

        if (tipo != null) {
            spec = spec.and((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("policyType"), tipo));
        }

        if (estado != null) {
            spec = spec.and((root, query, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), estado));
        }

        return policyRepository.findAll(spec).stream()
                .map(PolicyMapper::toResponse)
                .toList();
    }

    public List<RiskResponse> getPolicyRisks(Long policyId) {
        getPolicyOrThrow(policyId);

        return riskRepository.findByPolicyId(policyId).stream()
                .map(RiskMapper::toResponse)
                .toList();
    }

    @Transactional
    public PolicyResponse renewPolicy(Long policyId) {
        Policy policy = getPolicyOrThrow(policyId);

        if (policy.getStatus() == PolicyStatus.CANCELADA) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "A cancelled policy cannot be renewed");
        }

        BigDecimal adjustedMonthlyRent = applyIpc(policy.getMonthlyRentValue());
        policy.setMonthlyRentValue(adjustedMonthlyRent);
        policy.setPremium(calculatePremium(adjustedMonthlyRent, policy.getDurationMonths()));
        policy.setStatus(PolicyStatus.RENOVADA);

        LocalDate newStartDate = LocalDate.now();
        policy.setStartDate(newStartDate);
        policy.setEndDate(newStartDate.plusMonths(policy.getDurationMonths().longValue()));

        Policy savedPolicy = policyRepository.save(policy);
        coreMockService.logPolicyEvent("RENOVACION_POLIZA", savedPolicy.getId());

        return PolicyMapper.toResponse(savedPolicy);
    }

    @Transactional
    public PolicyResponse cancelPolicy(Long policyId) {
        Policy policy = getPolicyOrThrow(policyId);

        policy.setStatus(PolicyStatus.CANCELADA);

        List<Risk> risks = riskRepository.findByPolicyId(policyId);
        risks.forEach(risk -> risk.setStatus(RiskStatus.CANCELADO));
        riskRepository.saveAll(risks);

        Policy savedPolicy = policyRepository.save(policy);
        coreMockService.logPolicyEvent("CANCELACION_POLIZA", savedPolicy.getId());

        return PolicyMapper.toResponse(savedPolicy);
    }

    @Transactional
    public RiskResponse addRiskToPolicy(Long policyId, CreateRiskRequest request) {
        Policy policy = getPolicyOrThrow(policyId);

        if (policy.getPolicyType() != PolicyType.COLECTIVA) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Risks can only be added to COLECTIVA policies");
        }

        if (policy.getStatus() == PolicyStatus.CANCELADA) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "Cannot add risks to a cancelled policy");
        }

        Risk risk = new Risk();
        risk.setPolicy(policy);
        risk.setRiskType(request.riskType());
        risk.setStatus(RiskStatus.ACTIVO);
        risk.setInsuredAsset(request.insuredAsset());
        risk.setTenantReference(request.tenantReference());
        risk.setCoverageAmount(request.coverageAmount().setScale(2, RoundingMode.HALF_UP));

        Risk savedRisk = riskRepository.save(risk);
        coreMockService.logRiskEvent("CREACION_RIESGO", savedRisk.getId(), policy.getId());

        return RiskMapper.toResponse(savedRisk);
    }

    private Policy getPolicyOrThrow(Long policyId) {
        return policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy not found with id " + policyId));
    }

    private BigDecimal applyIpc(BigDecimal monthlyRentValue) {
        BigDecimal factor = BigDecimal.ONE.add(appProperties.getIpcRate());
        return monthlyRentValue.multiply(factor).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculatePremium(BigDecimal monthlyRentValue, Integer durationMonths) {
        return monthlyRentValue.multiply(BigDecimal.valueOf(durationMonths)).setScale(2, RoundingMode.HALF_UP);
    }
}
