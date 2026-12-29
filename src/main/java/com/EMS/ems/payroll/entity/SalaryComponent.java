package com.EMS.ems.payroll.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="payroll_salary_components", uniqueConstraints=@UniqueConstraint(name="uk_salary_component_code", columnNames="code"))
public class SalaryComponent {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=40) private String code;
    @Column(nullable=false, length=100) private String name;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=30) private Category category;
    @Column(nullable=false) private boolean active=true;
    @Column(precision=9, scale=4) private BigDecimal defaultPercentage;
    public enum Category { EARNING, EMPLOYEE_DEDUCTION, EMPLOYER_CONTRIBUTION }
    public Long getId(){return id;} public String getCode(){return code;} public void setCode(String v){code=v;}
    public String getName(){return name;} public void setName(String v){name=v;} public Category getCategory(){return category;} public void setCategory(Category v){category=v;}
    public boolean isActive(){return active;} public void setActive(boolean v){active=v;} public BigDecimal getDefaultPercentage(){return defaultPercentage;} public void setDefaultPercentage(BigDecimal v){defaultPercentage=v;}
}
