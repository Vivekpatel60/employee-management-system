package com.EMS.ems.payroll.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="payroll_salary_structure_items", uniqueConstraints=@UniqueConstraint(name="uk_structure_component",columnNames={"salary_structure_id","salary_component_id"}))
public class SalaryStructureItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false,fetch=FetchType.LAZY) @JoinColumn(name="salary_structure_id",nullable=false) private SalaryStructure salaryStructure;
    @ManyToOne(optional=false,fetch=FetchType.EAGER) @JoinColumn(name="salary_component_id",nullable=false) private SalaryComponent component;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal monthlyAmount=BigDecimal.ZERO;
    @Column(precision=9,scale=4) private BigDecimal percentage;
    public Long getId(){return id;} public SalaryStructure getSalaryStructure(){return salaryStructure;} public void setSalaryStructure(SalaryStructure v){salaryStructure=v;}
    public SalaryComponent getComponent(){return component;} public void setComponent(SalaryComponent v){component=v;} public BigDecimal getMonthlyAmount(){return monthlyAmount;} public void setMonthlyAmount(BigDecimal v){monthlyAmount=v;}
    public BigDecimal getPercentage(){return percentage;} public void setPercentage(BigDecimal v){percentage=v;}
}
