package com.EMS.ems.payroll.entity;

import com.EMS.ems.entity.Employee;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Table(name="payroll_salary_revisions",indexes=@Index(name="ix_salary_revision_employee_date",columnList="employee_id,effective_from"))
public class SalaryRevision {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="employee_id",nullable=false) private Employee employee;
    @ManyToOne(optional=false) @JoinColumn(name="salary_structure_id",nullable=false) private SalaryStructure salaryStructure;
    @Column(nullable=false) private LocalDate effectiveFrom;
    private LocalDate effectiveTo;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal annualCtc;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal monthlyCtc;
    @Column(length=250) private String reason;
    public Long getId(){return id;} public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;}
    public SalaryStructure getSalaryStructure(){return salaryStructure;} public void setSalaryStructure(SalaryStructure v){salaryStructure=v;}
    public LocalDate getEffectiveFrom(){return effectiveFrom;} public void setEffectiveFrom(LocalDate v){effectiveFrom=v;} public LocalDate getEffectiveTo(){return effectiveTo;} public void setEffectiveTo(LocalDate v){effectiveTo=v;}
    public BigDecimal getAnnualCtc(){return annualCtc;} public void setAnnualCtc(BigDecimal v){annualCtc=v;} public BigDecimal getMonthlyCtc(){return monthlyCtc;} public void setMonthlyCtc(BigDecimal v){monthlyCtc=v;} public String getReason(){return reason;} public void setReason(String v){reason=v;}
}
