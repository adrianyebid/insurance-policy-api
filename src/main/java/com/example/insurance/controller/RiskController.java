package com.example.insurance.controller;

import com.example.insurance.dto.risk.RiskResponse;
import com.example.insurance.service.RiskService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/riesgos")
@RequiredArgsConstructor
public class RiskController {

    private final RiskService riskService;

    @PostMapping("/{id}/cancelar")
    public RiskResponse cancelRisk(@PathVariable Long id) {
        return riskService.cancelRisk(id);
    }
}
