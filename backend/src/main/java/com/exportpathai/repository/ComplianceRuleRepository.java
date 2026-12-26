package com.exportpathai.repository;

import com.exportpathai.model.ComplianceRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ComplianceRuleRepository extends JpaRepository<ComplianceRule, Long> {

    List<ComplianceRule> findByProductScopeInAndCountryScopeIn(
            List<String> productScopes,
            List<String> countryScopes
    );
}
