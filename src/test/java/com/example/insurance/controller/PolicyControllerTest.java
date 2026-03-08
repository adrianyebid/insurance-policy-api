package com.example.insurance.controller;

import com.example.insurance.config.ApiKeyFilter;
import com.example.insurance.config.AppProperties;
import com.example.insurance.dto.policy.PolicyResponse;
import com.example.insurance.dto.risk.RiskResponse;
import com.example.insurance.entity.enums.PolicyStatus;
import com.example.insurance.entity.enums.PolicyType;
import com.example.insurance.entity.enums.RiskStatus;
import com.example.insurance.exception.BusinessException;
import com.example.insurance.exception.GlobalExceptionHandler;
import com.example.insurance.service.PolicyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = PolicyController.class)
@Import({ApiKeyFilter.class, GlobalExceptionHandler.class})
class PolicyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PolicyService policyService;

    @MockBean
    private AppProperties appProperties;

    @BeforeEach
    void setUp() {
        when(appProperties.getApiKey()).thenReturn("123456");
    }

    @Test
    void getPoliciesShouldReturnOk() throws Exception {
        PolicyResponse policy = new PolicyResponse(
                1L,
                "POL-001",
                PolicyType.COLECTIVA,
                PolicyStatus.ACTIVA,
                new BigDecimal("1000.00"),
                new BigDecimal("12000.00"),
                12,
                LocalDate.now(),
                LocalDate.now().plusMonths(12),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(policyService.listPolicies(eq(PolicyType.COLECTIVA), eq(PolicyStatus.ACTIVA))).thenReturn(List.of(policy));

        mockMvc.perform(get("/polizas")
                        .header("x-api-key", "123456")
                        .param("tipo", "COLECTIVA")
                        .param("estado", "ACTIVA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].policyNumber").value("POL-001"));
    }

    @Test
    void getPoliciesShouldReturnUnauthorizedWhenApiKeyIsMissing() throws Exception {
        mockMvc.perform(get("/polizas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Unauthorized"));
    }

    @Test
    void renewPolicyShouldReturnOk() throws Exception {
        PolicyResponse renewed = new PolicyResponse(
                2L,
                "POL-002",
                PolicyType.COLECTIVA,
                PolicyStatus.RENOVADA,
                new BigDecimal("1100.00"),
                new BigDecimal("13200.00"),
                12,
                LocalDate.now(),
                LocalDate.now().plusMonths(12),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(policyService.renewPolicy(2L)).thenReturn(renewed);

        mockMvc.perform(post("/polizas/2/renovar")
                        .header("x-api-key", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RENOVADA"));
    }

    @Test
    void addRiskShouldReturnBadRequestForBusinessRuleViolation() throws Exception {
        when(policyService.addRiskToPolicy(eq(1L), any()))
                .thenThrow(new BusinessException(HttpStatus.BAD_REQUEST, "Risks can only be added to COLECTIVA policies"));

        mockMvc.perform(post("/polizas/1/riesgos")
                        .header("x-api-key", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "riskType": "ROBO",
                                  "insuredAsset": "Apartamento",
                                  "tenantReference": "TEN-1",
                                  "coverageAmount": 50000
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Risks can only be added to COLECTIVA policies"));
    }

    @Test
    void getPolicyRisksShouldReturnOk() throws Exception {
        RiskResponse risk = new RiskResponse(
                8L,
                3L,
                "ROBO",
                RiskStatus.ACTIVO,
                "Local",
                "TEN-8",
                new BigDecimal("20000.00"),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(policyService.getPolicyRisks(3L)).thenReturn(List.of(risk));

        mockMvc.perform(get("/polizas/3/riesgos")
                        .header("x-api-key", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].riskType").value("ROBO"));
    }
}
