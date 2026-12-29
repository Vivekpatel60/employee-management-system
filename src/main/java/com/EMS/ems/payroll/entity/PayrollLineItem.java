package com.EMS.ems.payroll.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="payroll_line_items",indexes=@Index(name="ix_payroll_line_employee",columnList="employee_payroll_id"))
public class PayrollLineItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="employee_payroll_id",nullable=false) private EmployeePayroll employeePayroll;
    private String componentCode; private String componentName;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private SalaryComponent.Category category;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
    @Column(name="statutory_policy_id") private Long statutoryPolicyId;
    @Column(name="statutory_rule_version",length=80) private String statutoryRuleVersion;
    @Column(name="statutory_wage_base",precision=19,scale=2) private BigDecimal statutoryWageBase;
    @Column(name="statutory_rate",precision=9,scale=4) private BigDecimal statutoryRate;
    @Column(name="statutory_jurisdiction",length=20) private String statutoryJurisdiction;
    @Column(name="statutory_tier",length=40) private String statutoryTier;
    @Column(name="statutory_source_reference",length=500) private String statutorySourceReference;
    public Long getId(){return id;} public EmployeePayroll getEmployeePayroll(){return employeePayroll;} public void setEmployeePayroll(EmployeePayroll v){employeePayroll=v;}
    public String getComponentCode(){return componentCode;} public void setComponentCode(String v){componentCode=v;} public String getComponentName(){return componentName;} public void setComponentName(String v){componentName=v;}
    public SalaryComponent.Category getCategory(){return category;} public void setCategory(SalaryComponent.Category v){category=v;} public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
    public Long getStatutoryPolicyId(){return statutoryPolicyId;} public void setStatutoryPolicyId(Long v){statutoryPolicyId=v;} public String getStatutoryRuleVersion(){return statutoryRuleVersion;} public void setStatutoryRuleVersion(String v){statutoryRuleVersion=v;} public BigDecimal getStatutoryWageBase(){return statutoryWageBase;} public void setStatutoryWageBase(BigDecimal v){statutoryWageBase=v;} public BigDecimal getStatutoryRate(){return statutoryRate;} public void setStatutoryRate(BigDecimal v){statutoryRate=v;}
    public String getStatutoryJurisdiction(){return statutoryJurisdiction;} public void setStatutoryJurisdiction(String v){statutoryJurisdiction=v;} public String getStatutoryTier(){return statutoryTier;} public void setStatutoryTier(String v){statutoryTier=v;} public String getStatutorySourceReference(){return statutorySourceReference;} public void setStatutorySourceReference(String v){statutorySourceReference=v;}
}
