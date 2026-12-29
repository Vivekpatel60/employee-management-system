package com.EMS.ems.payroll.entity;

import com.EMS.ems.entity.Employee;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="payroll_adjustments",indexes=@Index(name="ix_adjustment_employee_period",columnList="employee_id,period_year,period_month,status"))
public class PayrollAdjustment {
    public enum Status { PENDING, APPROVED, REJECTED, APPLIED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="employee_id",nullable=false) private Employee employee;
    @ManyToOne @JoinColumn(name="employee_payroll_id") private EmployeePayroll employeePayroll;
    @Column(name="period_year",nullable=false) private int year; @Column(name="period_month",nullable=false) private int month;
    @Column(nullable=false,length=40) private String componentCode; @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private SalaryComponent.Category category=SalaryComponent.Category.EMPLOYEE_DEDUCTION;
    @Column(nullable=false,length=250) private String reason;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) private Status status=Status.PENDING;
    public Long getId(){return id;} public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;} public EmployeePayroll getEmployeePayroll(){return employeePayroll;} public void setEmployeePayroll(EmployeePayroll v){employeePayroll=v;}
    public int getYear(){return year;} public void setYear(int v){year=v;} public int getMonth(){return month;} public void setMonth(int v){month=v;} public String getComponentCode(){return componentCode;} public void setComponentCode(String v){componentCode=v;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;} public String getReason(){return reason;} public void setReason(String v){reason=v;} public Status getStatus(){return status;} public void setStatus(Status v){status=v;}
    public SalaryComponent.Category getCategory(){return category;} public void setCategory(SalaryComponent.Category v){category=v;}
}
