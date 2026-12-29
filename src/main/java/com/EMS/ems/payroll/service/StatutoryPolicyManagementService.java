package com.EMS.ems.payroll.service;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.StatutoryPolicyInput;
import com.EMS.ems.payroll.entity.StatutoryPolicy;
import com.EMS.ems.payroll.repository.StatutoryPolicyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
@Service
class StatutoryPolicyManagementService {
 private final StatutoryPolicyRepository policies;
 StatutoryPolicyManagementService(StatutoryPolicyRepository policies){this.policies=policies; }

    @Transactional
    public StatutoryPolicy create(StatutoryPolicyInput input, String actor) {
        if (input.effectiveTo() != null && input.effectiveTo().isBefore(input.effectiveFrom()))
            throw new BusinessRuleViolationException("Policy effectiveTo must be on or after effectiveFrom.");
        if ((input.contributionWageCap() != null && input.contributionWageCap().signum() < 0)
                || (input.eligibilityWageFloor() != null && input.eligibilityWageFloor().signum() < 0)
                || (input.eligibilityWageCeiling() != null && input.eligibilityWageCeiling().signum() < 0))
            throw new BusinessRuleViolationException("Policy wage limits cannot be negative.");
        if (input.eligibilityWageFloor() != null && input.eligibilityWageCeiling() != null
                && input.eligibilityWageCeiling().compareTo(input.eligibilityWageFloor()) < 0)
            throw new BusinessRuleViolationException("Policy eligibility ceiling must be at or above its floor.");

        String code = input.policyCode().trim().toUpperCase(Locale.ROOT);
        String jurisdiction = input.jurisdictionCode().trim().toUpperCase(Locale.ROOT);
        String tier = input.tierCode().trim().toUpperCase(Locale.ROOT);
        List<StatutoryPolicy> versions = policies.findAll().stream()
                .filter(p -> p.getPolicyCode().equalsIgnoreCase(code)
                        && p.getJurisdictionCode().equalsIgnoreCase(jurisdiction)
                        && p.getTierCode().equalsIgnoreCase(tier))
                .toList();
        if (versions.stream().anyMatch(p -> p.getEffectiveFrom().equals(input.effectiveFrom())))
            throw new BusinessRuleViolationException("A statutory policy version already exists for that effective date.");
        versions.stream()
                .filter(p -> p.isActive() && p.getEffectiveFrom().isBefore(input.effectiveFrom())
                        && (p.getEffectiveTo() == null || !p.getEffectiveTo().isBefore(input.effectiveFrom())))
                .findFirst()
                .ifPresent(p -> p.setEffectiveTo(input.effectiveFrom().minusDays(1)));
        if (versions.stream().anyMatch(p -> p.getEffectiveFrom().isAfter(input.effectiveFrom())
                && (input.effectiveTo() == null || !p.getEffectiveFrom().isAfter(input.effectiveTo()))))
            throw new BusinessRuleViolationException("Policy effective date overlaps a future version.");

        StatutoryPolicy policy = new StatutoryPolicy();
        policy.setPolicyCode(code);
        policy.setComponentName(input.componentName().trim());
        policy.setJurisdictionCode(jurisdiction);
        policy.setTierCode(tier);
        policy.setRuleVersion(input.ruleVersion().trim());
        policy.setSourceReference(input.sourceReference().trim());
        policy.setEffectiveFrom(input.effectiveFrom());
        policy.setEffectiveTo(input.effectiveTo());
        policy.setWageBasis(input.wageBasis());
        policy.setCalculationMode(input.calculationMode());
        policy.setEmployeeRate(input.employeeRate());
        policy.setEmployerRate(input.employerRate());
        policy.setEmployeeFixed(input.employeeFixed());
        policy.setEmployerFixed(input.employerFixed());
        policy.setContributionWageCap(input.contributionWageCap());
        policy.setEligibilityWageFloor(input.eligibilityWageFloor());
        policy.setEligibilityWageCeiling(input.eligibilityWageCeiling());
        policy.setActive(input.active() == null || input.active());
        policy.setCreatedBy(actor);
        return policies.save(policy); }

    @Transactional(readOnly = true)
    public List<StatutoryPolicy> findAll() {
        return policies.findAllByOrderByPolicyCodeAscJurisdictionCodeAscEffectiveFromDesc(); }

    @Transactional(readOnly = true)
    public List<StatutoryPolicy> effectivePolicies(String jurisdiction, LocalDate periodEnd) {
        String scope = jurisdiction == null || jurisdiction.isBlank()
                ? "IN" : jurisdiction.toUpperCase(Locale.ROOT);
        List<StatutoryPolicy> effective = policies.findAll().stream()
                .filter(p -> !p.getEffectiveFrom().isAfter(periodEnd)
                        && (p.getEffectiveTo() == null || !p.getEffectiveTo().isBefore(periodEnd)))
                .toList();
        Map<String, List<StatutoryPolicy>> byCode = effective.stream()
                .collect(Collectors.groupingBy(StatutoryPolicy::getPolicyCode));
        List<StatutoryPolicy> selected = new ArrayList<>();
        for (List<StatutoryPolicy> sameCode : byCode.values()) {
            List<StatutoryPolicy> local = sameCode.stream()
                    .filter(p -> p.getJurisdictionCode().equalsIgnoreCase(scope)).toList();
            selected.addAll(!local.isEmpty() ? local : sameCode.stream()
                    .filter(p -> p.getJurisdictionCode().equalsIgnoreCase("IN")).toList());
        }
        return selected;
    }
}
