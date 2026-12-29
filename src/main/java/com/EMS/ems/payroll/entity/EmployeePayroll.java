package com.EMS.ems.payroll.entity;

import com.EMS.ems.entity.Employee;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "employee_payrolls", uniqueConstraints = @UniqueConstraint(name = "uk_run_employee", columnNames = {"payroll_run_id", "employee_id"}), indexes = @Index(name = "ix_employee_payroll_owner", columnList = "employee_id,payroll_run_id"))
public class EmployeePayroll {
    public enum Status {CALCULATED, PAID, PARTIALLY_PAID, PAYMENT_FAILED}

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "payroll_run_id", nullable = false)
    private PayrollRun payrollRun;
    @ManyToOne(optional = false)
    @JoinColumn(name = "employee_id", nullable = false)
    private Employee employee;
    @ManyToOne(optional = false)
    @JoinColumn(name = "salary_revision_id", nullable = false)
    private SalaryRevision salaryRevision;
    @Column(length = 50)
    private String employeeCodeSnapshot;
    @Column(length = 120)
    private String departmentSnapshot;
    @Column(length = 120)
    private String designationSnapshot;
    private java.time.LocalDate joiningDateSnapshot;
    @Column(length = 12)
    private String maskedBankAccountSnapshot;
    @Column(name = "jurisdiction_snapshot", length = 20)
    private String jurisdictionSnapshot;
    private int workingDays;
    private int presentDays;
    private int paidLeaveDays;
    private int unpaidLeaveDays;
    private int payableDays;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal gross = BigDecimal.ZERO;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal deductions = BigDecimal.ZERO;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal employerContributions = BigDecimal.ZERO;
    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal net = BigDecimal.ZERO;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Status status = Status.CALCULATED;
    @OneToMany(mappedBy = "employeePayroll", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PayrollLineItem> lines = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public PayrollRun getPayrollRun() {
        return payrollRun;
    }

    public void setPayrollRun(PayrollRun v) {
        payrollRun = v;
    }

    public Employee getEmployee() {
        return employee;
    }

    public void setEmployee(Employee v) {
        employee = v;
    }

    public SalaryRevision getSalaryRevision() {
        return salaryRevision;
    }

    public void setSalaryRevision(SalaryRevision v) {
        salaryRevision = v;
    }

    public String getEmployeeCodeSnapshot() {
        return employeeCodeSnapshot;
    }

    public void setEmployeeCodeSnapshot(String v) {
        employeeCodeSnapshot = v;
    }

    public String getDepartmentSnapshot() {
        return departmentSnapshot;
    }

    public void setDepartmentSnapshot(String v) {
        departmentSnapshot = v;
    }

    public String getDesignationSnapshot() {
        return designationSnapshot;
    }

    public void setDesignationSnapshot(String v) {
        designationSnapshot = v;
    }

    public java.time.LocalDate getJoiningDateSnapshot() {
        return joiningDateSnapshot;
    }

    public void setJoiningDateSnapshot(java.time.LocalDate v) {
        joiningDateSnapshot = v;
    }

    public String getMaskedBankAccountSnapshot() {
        return maskedBankAccountSnapshot;
    }

    public void setMaskedBankAccountSnapshot(String v) {
        maskedBankAccountSnapshot = v;
    }

    public String getJurisdictionSnapshot() {
        return jurisdictionSnapshot;
    }

    public void setJurisdictionSnapshot(String v) {
        jurisdictionSnapshot = v;
    }

    public int getWorkingDays() {
        return workingDays;
    }

    public void setWorkingDays(int v) {
        workingDays = v;
    }

    public int getPresentDays() {
        return presentDays;
    }

    public void setPresentDays(int v) {
        presentDays = v;
    }

    public int getPaidLeaveDays() {
        return paidLeaveDays;
    }

    public void setPaidLeaveDays(int v) {
        paidLeaveDays = v;
    }

    public int getUnpaidLeaveDays() {
        return unpaidLeaveDays;
    }

    public void setUnpaidLeaveDays(int v) {
        unpaidLeaveDays = v;
    }

    public int getPayableDays() {
        return payableDays;
    }

    public void setPayableDays(int v) {
        payableDays = v;
    }

    public BigDecimal getGross() {
        return gross;
    }

    public void setGross(BigDecimal v) {
        gross = v;
    }

    public BigDecimal getDeductions() {
        return deductions;
    }

    public void setDeductions(BigDecimal v) {
        deductions = v;
    }

    public BigDecimal getEmployerContributions() {
        return employerContributions;
    }

    public void setEmployerContributions(BigDecimal v) {
        employerContributions = v;
    }

    public BigDecimal getNet() {
        return net;
    }

    public void setNet(BigDecimal v) {
        net = v;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status v) {
        status = v;
    }

    public List<PayrollLineItem> getLines() {
        return lines;
    }
}
