package com.example.insurance.config;

import com.example.insurance.entity.Policy;
import com.example.insurance.entity.Risk;
import com.example.insurance.entity.enums.PolicyStatus;
import com.example.insurance.entity.enums.PolicyType;
import com.example.insurance.entity.enums.RiskStatus;
import com.example.insurance.repository.PolicyRepository;
import com.example.insurance.repository.RiskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Configuration
@RequiredArgsConstructor
public class DataLoader {

    @Bean
    CommandLineRunner loadData(PolicyRepository policyRepository, RiskRepository riskRepository) {
        return args -> {
            if (policyRepository.count() > 0) {
                return;
            }

            Policy individual = new Policy();
            individual.setPolicyNumber("POL-IND-001");
            individual.setPolicyType(PolicyType.INDIVIDUAL);
            individual.setStatus(PolicyStatus.ACTIVA);
            individual.setMonthlyRentValue(new BigDecimal("1200.00"));
            individual.setDurationMonths(12);
            individual.setPremium(calculatePremium(individual.getMonthlyRentValue(), individual.getDurationMonths()));
            individual.setStartDate(LocalDate.now().minusMonths(2));
            individual.setEndDate(LocalDate.now().plusMonths(10));
            individual = policyRepository.save(individual);

            Risk individualRisk = new Risk();
            individualRisk.setPolicy(individual);
            individualRisk.setRiskType("INCENDIO");
            individualRisk.setStatus(RiskStatus.ACTIVO);
            individualRisk.setInsuredAsset("Apartamento 501");
            individualRisk.setTenantReference("TEN-IND-001");
            individualRisk.setCoverageAmount(new BigDecimal("50000.00"));
            riskRepository.save(individualRisk);

            Policy collective = new Policy();
            collective.setPolicyNumber("POL-COL-001");
            collective.setPolicyType(PolicyType.COLECTIVA);
            collective.setStatus(PolicyStatus.ACTIVA);
            collective.setMonthlyRentValue(new BigDecimal("2000.00"));
            collective.setDurationMonths(12);
            collective.setPremium(calculatePremium(collective.getMonthlyRentValue(), collective.getDurationMonths()));
            collective.setStartDate(LocalDate.now().minusMonths(1));
            collective.setEndDate(LocalDate.now().plusMonths(11));
            collective = policyRepository.save(collective);

            Risk collectiveRisk1 = new Risk();
            collectiveRisk1.setPolicy(collective);
            collectiveRisk1.setRiskType("INUNDACION");
            collectiveRisk1.setStatus(RiskStatus.ACTIVO);
            collectiveRisk1.setInsuredAsset("Local Comercial A1");
            collectiveRisk1.setTenantReference("TEN-COL-101");
            collectiveRisk1.setCoverageAmount(new BigDecimal("80000.00"));
            riskRepository.save(collectiveRisk1);

            Risk collectiveRisk2 = new Risk();
            collectiveRisk2.setPolicy(collective);
            collectiveRisk2.setRiskType("ROBO");
            collectiveRisk2.setStatus(RiskStatus.ACTIVO);
            collectiveRisk2.setInsuredAsset("Local Comercial A2");
            collectiveRisk2.setTenantReference("TEN-COL-102");
            collectiveRisk2.setCoverageAmount(new BigDecimal("65000.00"));
            riskRepository.save(collectiveRisk2);

            Policy cancelled = new Policy();
            cancelled.setPolicyNumber("POL-COL-002");
            cancelled.setPolicyType(PolicyType.COLECTIVA);
            cancelled.setStatus(PolicyStatus.CANCELADA);
            cancelled.setMonthlyRentValue(new BigDecimal("1800.00"));
            cancelled.setDurationMonths(12);
            cancelled.setPremium(calculatePremium(cancelled.getMonthlyRentValue(), cancelled.getDurationMonths()));
            cancelled.setStartDate(LocalDate.now().minusMonths(8));
            cancelled.setEndDate(LocalDate.now().plusMonths(4));
            policyRepository.save(cancelled);
        };
    }

    private BigDecimal calculatePremium(BigDecimal monthlyRent, Integer durationMonths) {
        return monthlyRent.multiply(BigDecimal.valueOf(durationMonths)).setScale(2, RoundingMode.HALF_UP);
    }
}
