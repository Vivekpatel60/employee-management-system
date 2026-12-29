package com.EMS.ems.payroll.entity;

import com.EMS.ems.entity.Employee;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity @Table(name="employee_incentives",indexes=@Index(name="ix_incentive_employee_period",columnList="employee_id,period_year,period_month"))
public class EmployeeIncentive {
    public enum Status { PENDING, APPROVED, REJECTED, CONSUMED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="employee_id",nullable=false) private Employee employee;
    @Column(name="period_year",nullable=false) private int year; @Column(name="period_month",nullable=false) private int month;
    @Column(nullable=false) private int ratingStars;
    @Column(nullable=false,precision=9,scale=4) private BigDecimal percentage;
    @Column(nullable=false,precision=19,scale=2) private BigDecimal amount;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) private Status status=Status.PENDING;
    public Long getId(){return id;} public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;} public int getYear(){return year;} public void setYear(int v){year=v;} public int getMonth(){return month;} public void setMonth(int v){month=v;}
    public int getRatingStars(){return ratingStars;} public void setRatingStars(int v){ratingStars=v;} public BigDecimal getPercentage(){return percentage;} public void setPercentage(BigDecimal v){percentage=v;} public BigDecimal getAmount(){return amount;} public void setAmount(BigDecimal v){amount=v;}
    public Status getStatus(){return status;} public void setStatus(Status v){status=v;}
}
