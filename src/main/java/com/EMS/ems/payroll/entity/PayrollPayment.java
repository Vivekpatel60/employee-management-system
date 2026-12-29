package com.EMS.ems.payroll.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity @Table(name="payroll_payments",indexes=@Index(name="ix_payment_payroll",columnList="employee_payroll_id,payment_date"))
public class PayrollPayment {
    public enum Status { SUCCESS, FAILED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="employee_payroll_id",nullable=false) private EmployeePayroll employeePayroll;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
    @Column(name="payment_date",nullable=false) private LocalDate paymentDate;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) private Status status;
    private String reference; private String recordedBy;
    public Long getId(){return id;} public EmployeePayroll getEmployeePayroll(){return employeePayroll;} public void setEmployeePayroll(EmployeePayroll v){employeePayroll=v;}
    public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;} public LocalDate getPaymentDate(){return paymentDate;} public void setPaymentDate(LocalDate v){paymentDate=v;}
    public Status getStatus(){return status;} public void setStatus(Status v){status=v;} public String getReference(){return reference;} public void setReference(String v){reference=v;} public String getRecordedBy(){return recordedBy;} public void setRecordedBy(String v){recordedBy=v;}
}
