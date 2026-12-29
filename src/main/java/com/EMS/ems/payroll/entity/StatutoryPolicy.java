package com.EMS.ems.payroll.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "payroll_statutory_policies", uniqueConstraints = @UniqueConstraint(name = "uk_payroll_policy_version", columnNames = {"policy_code", "jurisdiction_code", "tier_code", "effective_from"}), indexes = @Index(name = "ix_payroll_policy_lookup", columnList = "policy_code,jurisdiction_code,effective_from,effective_to,active"))
public class StatutoryPolicy {
    public enum WageBasis {BASIC, GROSS_EARNINGS, CTC}

    public enum CalculationMode {RATE, FIXED, RATE_PLUS_FIXED, MANUAL}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "policy_code", nullable = false, length = 40)
    private String policyCode;
    @Column(name = "component_name", nullable = false, length = 100)
    private String componentName;
    @Column(name = "jurisdiction_code", nullable = false, length = 20)
    private String jurisdictionCode;
    @Column(name = "tier_code", nullable = false, length = 40)
    private String tierCode = "DEFAULT";
    @Column(name = "rule_version", nullable = false, length = 80)
    private String ruleVersion;
    @Column(name = "source_reference", nullable = false, length = 500)
    private String sourceReference;
    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;
    @Column(name = "effective_to")
    private LocalDate effectiveTo;
    @Enumerated(EnumType.STRING)
    @Column(name = "wage_basis", nullable = false, length = 20)
    private WageBasis wageBasis;
    @Enumerated(EnumType.STRING)
    @Column(name = "calculation_mode", nullable = false, length = 20)
    private CalculationMode calculationMode = CalculationMode.RATE;
    @Column(name = "employee_rate", nullable = false, precision = 9, scale = 4)
    private BigDecimal employeeRate = BigDecimal.ZERO;
    @Column(name = "employer_rate", nullable = false, precision = 9, scale = 4)
    private BigDecimal employerRate = BigDecimal.ZERO;
    @Column(name = "employee_fixed", nullable = false, precision = 19, scale = 2)
    private BigDecimal employeeFixed = BigDecimal.ZERO;
    @Column(name = "employer_fixed", nullable = false, precision = 19, scale = 2)
    private BigDecimal employerFixed = BigDecimal.ZERO;
    @Column(name = "contribution_wage_cap", precision = 19, scale = 2)
    private BigDecimal contributionWageCap;
    @Column(name = "eligibility_wage_floor", precision = 19, scale = 2)
    private BigDecimal eligibilityWageFloor;
    @Column(name = "eligibility_wage_ceiling", precision = 19, scale = 2)
    private BigDecimal eligibilityWageCeiling;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_by", nullable = false, length = 100)
    private String createdBy;
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public String getPolicyCode() {
        return policyCode;
    }

    public void setPolicyCode(String v) {
        policyCode = v;
    }

    public String getComponentName() {
        return componentName;
    }

    public void setComponentName(String v) {
        componentName = v;
    }

    public String getJurisdictionCode() {
        return jurisdictionCode;
    }

    public void setJurisdictionCode(String v) {
        jurisdictionCode = v;
    }

    public String getTierCode() {
        return tierCode;
    }

    public void setTierCode(String v) {
        tierCode = v;
    }

    public String getRuleVersion() {
        return ruleVersion;
    }

    public void setRuleVersion(String v) {
        ruleVersion = v;
    }

    public String getSourceReference() {
        return sourceReference;
    }

    public void setSourceReference(String v) {
        sourceReference = v;
    }

    public LocalDate getEffectiveFrom() {
        return effectiveFrom;
    }

    public void setEffectiveFrom(LocalDate v) {
        effectiveFrom = v;
    }

    public LocalDate getEffectiveTo() {
        return effectiveTo;
    }

    public void setEffectiveTo(LocalDate v) {
        effectiveTo = v;
    }

    public WageBasis getWageBasis() {
        return wageBasis;
    }

    public void setWageBasis(WageBasis v) {
        wageBasis = v;
    }

    public BigDecimal getEmployeeRate() {
        return employeeRate;
    }

    public void setEmployeeRate(BigDecimal v) {
        employeeRate = v;
    }

    public BigDecimal getEmployerRate() {
        return employerRate;
    }

    public void setEmployerRate(BigDecimal v) {
        employerRate = v;
    }

    public CalculationMode getCalculationMode() {
        return calculationMode;
    }

    public void setCalculationMode(CalculationMode v) {
        calculationMode = v;
    }

    public BigDecimal getEmployeeFixed() {
        return employeeFixed;
    }

    public void setEmployeeFixed(BigDecimal v) {
        employeeFixed = v;
    }

    public BigDecimal getEmployerFixed() {
        return employerFixed;
    }

    public void setEmployerFixed(BigDecimal v) {
        employerFixed = v;
    }

    public BigDecimal getContributionWageCap() {
        return contributionWageCap;
    }

    public void setContributionWageCap(BigDecimal v) {
        contributionWageCap = v;
    }

    public BigDecimal getEligibilityWageFloor() {
        return eligibilityWageFloor;
    }

    public void setEligibilityWageFloor(BigDecimal v) {
        eligibilityWageFloor = v;
    }

    public BigDecimal getEligibilityWageCeiling() {
        return eligibilityWageCeiling;
    }

    public void setEligibilityWageCeiling(BigDecimal v) {
        eligibilityWageCeiling = v;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean v) {
        active = v;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String v) {
        createdBy = v;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
