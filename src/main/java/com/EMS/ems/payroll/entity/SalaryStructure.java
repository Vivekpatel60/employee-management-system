package com.EMS.ems.payroll.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "PayrollSalaryStructure")
@Table(name = "payroll_salary_structures")
public class SalaryStructure {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String name;
    @Column(nullable = false, length = 3)
    private String currency = "INR";
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal annualCtc = BigDecimal.ZERO;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal monthlyCtc = BigDecimal.ZERO;
    @Column(nullable = false)
    private boolean active = true;
    @OneToMany(mappedBy = "salaryStructure", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SalaryStructureItem> items = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String v) {
        name = v;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String v) {
        currency = v;
    }

    public BigDecimal getAnnualCtc() {
        return annualCtc;
    }

    public void setAnnualCtc(BigDecimal v) {
        annualCtc = v;
    }

    public BigDecimal getMonthlyCtc() {
        return monthlyCtc;
    }

    public void setMonthlyCtc(BigDecimal v) {
        monthlyCtc = v;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean v) {
        active = v;
    }

    public List<SalaryStructureItem> getItems() {
        return items;
    }
}
