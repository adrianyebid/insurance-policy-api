package com.example.insurance.controller;

import com.example.insurance.dto.policy.PolicyResponse;
import com.example.insurance.dto.risk.CreateRiskRequest;
import com.example.insurance.dto.risk.RiskResponse;
import com.example.insurance.entity.enums.PolicyStatus;
import com.example.insurance.entity.enums.PolicyType;
import com.example.insurance.service.PolicyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/polizas")
@RequiredArgsConstructor
public class PolicyController {

    private final PolicyService policyService;

    @GetMapping
    public List<PolicyResponse> listPolicies(
            @RequestParam(name = "tipo", required = false) PolicyType tipo,
            @RequestParam(name = "estado", required = false) PolicyStatus estado
    ) {
        return policyService.listPolicies(tipo, estado);
    }

    @GetMapping("/{id}/riesgos")
    public List<RiskResponse> getPolicyRisks(@PathVariable Long id) {
        return policyService.getPolicyRisks(id);
    }

    @PostMapping("/{id}/renovar")
    public PolicyResponse renewPolicy(@PathVariable Long id) {
        return policyService.renewPolicy(id);
    }

    @PostMapping("/{id}/cancelar")
    public PolicyResponse cancelPolicy(@PathVariable Long id) {
        return policyService.cancelPolicy(id);
    }

    @PostMapping("/{id}/riesgos")
    public RiskResponse addRiskToPolicy(@PathVariable Long id,
                                        @Valid @RequestBody CreateRiskRequest request) {
        return policyService.addRiskToPolicy(id, request);
    }
}
