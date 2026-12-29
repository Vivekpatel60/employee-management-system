
package com.EMS.ems.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "payroll_records",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"employee_id", "payroll_year", "payroll_month"}
        )
)
public class PayrollRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;

    @Column(name = "payroll_year", nullable = false)
    private Integer payrollYear;

    @Column(name = "payroll_month", nullable = false)
    private Integer payrollMonth;

    private Integer workingDays;
    private Integer unpaidLeaveDays;

    @Column(precision = 12, scale = 2)
    private BigDecimal basic;
    @Column(precision = 12, scale = 2)
    private BigDecimal hra;
    @Column(precision = 12, scale = 2)
    private BigDecimal conveyance;
    @Column(precision = 12, scale = 2)
    private BigDecimal specialAllowance;
    @Column(precision = 12, scale = 2)
    private BigDecimal gross;
    @Column(precision = 5, scale = 2)
    private BigDecimal pfPercentage;
    @Column(precision = 5, scale = 2)
    private BigDecimal tdsPercentage;
    @Column(precision = 12, scale = 2)
    private BigDecimal pfDeduction;
    @Column(precision = 12, scale = 2)
    private BigDecimal tdsDeduction;
    @Column(precision = 12, scale = 2)
    private BigDecimal unpaidLeaveDeduction;
    @Column(precision = 12, scale = 2)
    private BigDecimal netSalary;

    private LocalDateTime generatedAt;

    @PrePersist
    public void onCreate() {
        generatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Employee getEmployee() { return employee; }
    public void setEmployee(Employee employee) { this.employee = employee; }
    public Integer getPayrollYear() { return payrollYear; }
    public void setPayrollYear(Integer v) { payrollYear = v; }
    public Integer getPayrollMonth() { return payrollMonth; }
    public void setPayrollMonth(Integer v) { payrollMonth = v; }
    public Integer getWorkingDays() { return workingDays; }
    public void setWorkingDays(Integer v) { workingDays = v; }
    public Integer getUnpaidLeaveDays() { return unpaidLeaveDays; }
    public void setUnpaidLeaveDays(Integer v) { unpaidLeaveDays = v; }
    public BigDecimal getBasic() { return basic; }
    public void setBasic(BigDecimal v) { basic = v; }
    public BigDecimal getHra() { return hra; }
    public void setHra(BigDecimal v) { hra = v; }
    public BigDecimal getConveyance() { return conveyance; }
    public void setConveyance(BigDecimal v) { conveyance = v; }
    public BigDecimal getSpecialAllowance() { return specialAllowance; }
    public void setSpecialAllowance(BigDecimal v) { specialAllowance = v; }
    public BigDecimal getGross() { return gross; }
    public void setGross(BigDecimal v) { gross = v; }
    public BigDecimal getPfPercentage() { return pfPercentage; }
    public void setPfPercentage(BigDecimal v) { pfPercentage = v; }
    public BigDecimal getTdsPercentage() { return tdsPercentage; }
    public void setTdsPercentage(BigDecimal v) { tdsPercentage = v; }
    public BigDecimal getPfDeduction() { return pfDeduction; }
    public void setPfDeduction(BigDecimal v) { pfDeduction = v; }
    public BigDecimal getTdsDeduction() { return tdsDeduction; }
    public void setTdsDeduction(BigDecimal v) { tdsDeduction = v; }
    public BigDecimal getUnpaidLeaveDeduction() { return unpaidLeaveDeduction; }
    public void setUnpaidLeaveDeduction(BigDecimal v) { unpaidLeaveDeduction = v; }
    public BigDecimal getNetSalary() { return netSalary; }
    public void setNetSalary(BigDecimal v) { netSalary = v; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
}
