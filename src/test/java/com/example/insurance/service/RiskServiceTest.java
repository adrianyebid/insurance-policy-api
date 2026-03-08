package com.example.insurance.service;

import com.example.insurance.entity.Policy;
import com.example.insurance.entity.Risk;
import com.example.insurance.entity.enums.PolicyStatus;
import com.example.insurance.entity.enums.PolicyType;
import com.example.insurance.entity.enums.RiskStatus;
import com.example.insurance.exception.ResourceNotFoundException;
import com.example.insurance.repository.RiskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RiskServiceTest {

    @Mock
    private RiskRepository riskRepository;

    @Mock
    private CoreMockService coreMockService;

    @InjectMocks
    private RiskService riskService;

    @Test
    void cancelRiskShouldUpdateStatusAndNotifyCore() {
        Policy policy = new Policy();
        policy.setId(10L);
        policy.setPolicyNumber("POL-010");
        policy.setPolicyType(PolicyType.COLECTIVA);
        policy.setStatus(PolicyStatus.ACTIVA);
        policy.setMonthlyRentValue(new BigDecimal("1000.00"));
        policy.setDurationMonths(12);
        policy.setPremium(new BigDecimal("12000.00"));
        policy.setStartDate(LocalDate.now().minusMonths(1));
        policy.setEndDate(LocalDate.now().plusMonths(11));

        Risk risk = new Risk();
        risk.setId(20L);
        risk.setPolicy(policy);
        risk.setStatus(RiskStatus.ACTIVO);
        risk.setRiskType("ROBO");
        risk.setInsuredAsset("Local");
        risk.setTenantReference("TEN-20");
        risk.setCoverageAmount(new BigDecimal("20000.00"));

        when(riskRepository.findById(20L)).thenReturn(Optional.of(risk));
        when(riskRepository.save(any(Risk.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = riskService.cancelRisk(20L);

        assertEquals(RiskStatus.CANCELADO, response.status());
        verify(coreMockService).logRiskEvent("CANCELACION_RIESGO", 20L, 10L);
    }

    @Test
    void cancelRiskShouldThrowWhenNotFound() {
        when(riskRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> riskService.cancelRisk(999L));
    }
}
