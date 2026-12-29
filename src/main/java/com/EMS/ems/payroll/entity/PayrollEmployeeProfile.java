package com.EMS.ems.payroll.entity;

import com.EMS.ems.entity.Employee;
import jakarta.persistence.*;
import java.time.LocalDate;

@Entity @Table(name="payroll_employee_profiles",uniqueConstraints={@UniqueConstraint(name="uk_payroll_profile_employee",columnNames="employee_id"),@UniqueConstraint(name="uk_payroll_profile_code",columnNames="employee_code")})
public class PayrollEmployeeProfile {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false) @JoinColumn(name="employee_id",nullable=false) private Employee employee;
    @Column(name="employee_code",nullable=false,length=50) private String employeeCode;
    @Column(length=120) private String department;
    @Column(length=120) private String designation;
    private LocalDate joiningDate;
    @Column(name="bank_account_last_four",length=4) private String bankAccountLastFour;
    @Column(name="jurisdiction_code",nullable=false,length=20) private String jurisdictionCode="IN";
    public Long getId(){return id;} public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;} public String getEmployeeCode(){return employeeCode;} public void setEmployeeCode(String v){employeeCode=v;}
    public String getDepartment(){return department;} public void setDepartment(String v){department=v;} public String getDesignation(){return designation;} public void setDesignation(String v){designation=v;} public LocalDate getJoiningDate(){return joiningDate;} public void setJoiningDate(LocalDate v){joiningDate=v;}
    public String getBankAccountLastFour(){return bankAccountLastFour;} public void setBankAccountLastFour(String v){bankAccountLastFour=v;}
    public String getJurisdictionCode(){return jurisdictionCode;} public void setJurisdictionCode(String v){jurisdictionCode=v;}
}
