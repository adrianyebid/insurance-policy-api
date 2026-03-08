package com.example.insurance.repository;

import com.example.insurance.entity.Risk;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiskRepository extends JpaRepository<Risk, Long> {
    List<Risk> findByPolicyId(Long policyId);
}
