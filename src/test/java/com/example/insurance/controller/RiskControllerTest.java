package com.example.insurance.controller;

import com.example.insurance.config.ApiKeyFilter;
import com.example.insurance.config.AppProperties;
import com.example.insurance.dto.risk.RiskResponse;
import com.example.insurance.entity.enums.RiskStatus;
import com.example.insurance.exception.GlobalExceptionHandler;
import com.example.insurance.service.RiskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = RiskController.class)
@Import({ApiKeyFilter.class, GlobalExceptionHandler.class})
class RiskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RiskService riskService;

    @MockBean
    private AppProperties appProperties;

    @BeforeEach
    void setUp() {
        when(appProperties.getApiKey()).thenReturn("123456");
    }

    @Test
    void cancelRiskShouldReturnOk() throws Exception {
        RiskResponse response = new RiskResponse(
                9L,
                4L,
                "INCENDIO",
                RiskStatus.CANCELADO,
                "Bodega",
                "TEN-9",
                new BigDecimal("70000.00"),
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        when(riskService.cancelRisk(9L)).thenReturn(response);

        mockMvc.perform(post("/riesgos/9/cancelar")
                        .header("x-api-key", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));
    }
}
