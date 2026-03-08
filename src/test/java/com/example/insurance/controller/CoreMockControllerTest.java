package com.example.insurance.controller;

import com.example.insurance.config.ApiKeyFilter;
import com.example.insurance.config.AppProperties;
import com.example.insurance.exception.GlobalExceptionHandler;
import com.example.insurance.service.CoreMockService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = CoreMockController.class)
@Import({ApiKeyFilter.class, GlobalExceptionHandler.class})
class CoreMockControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CoreMockService coreMockService;

    @MockBean
    private AppProperties appProperties;

    @BeforeEach
    void setUp() {
        org.mockito.Mockito.when(appProperties.getApiKey()).thenReturn("123456");
    }

    @Test
    void createCoreEventShouldReturnOk() throws Exception {
        mockMvc.perform(post("/core-mock/evento")
                        .header("x-api-key", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "evento": "ACTUALIZACION",
                                  "polizaId": 555
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("CORE event logged successfully"));
    }
}
