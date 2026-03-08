package com.example.insurance.service;

import com.example.insurance.config.AppProperties;
import com.example.insurance.dto.risk.CreateRiskRequest;
import com.example.insurance.entity.Policy;
import com.example.insurance.entity.Risk;
import com.example.insurance.entity.enums.PolicyStatus;
import com.example.insurance.entity.enums.PolicyType;
import com.example.insurance.entity.enums.RiskStatus;
import com.example.insurance.exception.BusinessException;
import com.example.insurance.exception.ResourceNotFoundException;
import com.example.insurance.repository.PolicyRepository;
import com.example.insurance.repository.RiskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;

    @Mock
    private RiskRepository riskRepository;

    @Mock
    private CoreMockService coreMockService;

    private AppProperties appProperties;

    @InjectMocks
    private PolicyService policyService;

    @BeforeEach
    void setUp() {
        appProperties = new AppProperties();
        appProperties.setApiKey("123456");
        appProperties.setIpcRate(new BigDecimal("0.10"));

        policyService = new PolicyService(policyRepository, riskRepository, coreMockService, appProperties);
    }

    @Test
    void renewPolicyShouldApplyIpcAndPremiumCalculation() {
        Policy policy = buildPolicy(1L, PolicyType.COLECTIVA, PolicyStatus.ACTIVA, "1000.00", 12);

        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));
        when(policyRepository.save(any(Policy.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = policyService.renewPolicy(1L);

        assertEquals(PolicyStatus.RENOVADA, response.status());
        assertEquals(new BigDecimal("1100.00"), response.monthlyRentValue());
        assertEquals(new BigDecimal("13200.00"), response.premium());
        verify(coreMockService).logPolicyEvent("RENOVACION_POLIZA", 1L);
    }

    @Test
    void renewPolicyShouldFailWhenCancelled() {
        Policy cancelledPolicy = buildPolicy(2L, PolicyType.INDIVIDUAL, PolicyStatus.CANCELADA, "900.00", 12);
        when(policyRepository.findById(2L)).thenReturn(Optional.of(cancelledPolicy));

        assertThrows(BusinessException.class, () -> policyService.renewPolicy(2L));
        verify(policyRepository, never()).save(any(Policy.class));
    }

    @Test
    void cancelPolicyShouldCancelAllAssociatedRisks() {
        Policy policy = buildPolicy(3L, PolicyType.COLECTIVA, PolicyStatus.ACTIVA, "1500.00", 12);
        Risk riskA = buildRisk(11L, policy, RiskStatus.ACTIVO);
        Risk riskB = buildRisk(12L, policy, RiskStatus.ACTIVO);

        when(policyRepository.findById(3L)).thenReturn(Optional.of(policy));
        when(riskRepository.findByPolicyId(3L)).thenReturn(List.of(riskA, riskB));
        when(policyRepository.save(any(Policy.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = policyService.cancelPolicy(3L);

        assertEquals(PolicyStatus.CANCELADA, response.status());
        ArgumentCaptor<List<Risk>> captor = ArgumentCaptor.forClass(List.class);
        verify(riskRepository).saveAll(captor.capture());
        captor.getValue().forEach(r -> assertEquals(RiskStatus.CANCELADO, r.getStatus()));
        verify(coreMockService).logPolicyEvent("CANCELACION_POLIZA", 3L);
    }

    @Test
    void addRiskToPolicyShouldFailForIndividualPolicy() {
        Policy policy = buildPolicy(4L, PolicyType.INDIVIDUAL, PolicyStatus.ACTIVA, "1000.00", 12);
        CreateRiskRequest request = new CreateRiskRequest("ROBO", "Apartamento", "TEN-1", new BigDecimal("20000"));

        when(policyRepository.findById(4L)).thenReturn(Optional.of(policy));

        assertThrows(BusinessException.class, () -> policyService.addRiskToPolicy(4L, request));
        verify(riskRepository, never()).save(any(Risk.class));
    }

    @Test
    void getPolicyRisksShouldThrowWhenPolicyNotFound() {
        when(policyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> policyService.getPolicyRisks(99L));
        verify(riskRepository, never()).findByPolicyId(any());
    }

    @Test
    void listPoliciesShouldReturnMappedResponses() {
        Policy first = buildPolicy(1L, PolicyType.INDIVIDUAL, PolicyStatus.ACTIVA, "1000.00", 12);
        Policy second = buildPolicy(2L, PolicyType.COLECTIVA, PolicyStatus.RENOVADA, "1200.00", 6);
        when(policyRepository.findAll(any(org.springframework.data.jpa.domain.Specification.class)))
                .thenReturn(List.of(first, second));

        var responses = policyService.listPolicies(PolicyType.COLECTIVA, PolicyStatus.RENOVADA);

        assertEquals(2, responses.size());
        assertEquals("POL-001", responses.get(0).policyNumber());
        verify(policyRepository).findAll(any(org.springframework.data.jpa.domain.Specification.class));
    }

    private Policy buildPolicy(Long id, PolicyType type, PolicyStatus status, String rent, int months) {
        Policy policy = new Policy();
        policy.setId(id);
        policy.setPolicyNumber("POL-00" + id);
        policy.setPolicyType(type);
        policy.setStatus(status);
        policy.setMonthlyRentValue(new BigDecimal(rent));
        policy.setDurationMonths(months);
        policy.setPremium(new BigDecimal(rent).multiply(BigDecimal.valueOf(months)));
        policy.setStartDate(LocalDate.now().minusMonths(1));
        policy.setEndDate(LocalDate.now().plusMonths(11));
        return policy;
    }

    private Risk buildRisk(Long id, Policy policy, RiskStatus status) {
        Risk risk = new Risk();
        risk.setId(id);
        risk.setPolicy(policy);
        risk.setStatus(status);
        risk.setRiskType("INCENDIO");
        risk.setInsuredAsset("Asset");
        risk.setTenantReference("Tenant");
        risk.setCoverageAmount(new BigDecimal("10000"));
        return risk;
    }
}
