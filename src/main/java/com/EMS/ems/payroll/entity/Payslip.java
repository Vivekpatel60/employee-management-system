package com.EMS.ems.payroll.entity;

import com.EMS.ems.entity.Employee;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="payslips",uniqueConstraints={@UniqueConstraint(name="uk_payslip_number",columnNames="payslip_number"),@UniqueConstraint(name="uk_payslip_version",columnNames={"employee_payroll_id","version_number"})},indexes=@Index(name="ix_payslip_owner_period",columnList="employee_id,employee_payroll_id"))
public class Payslip {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="employee_id",nullable=false) private Employee employee;
    @ManyToOne(optional=false) @JoinColumn(name="employee_payroll_id",nullable=false) private EmployeePayroll employeePayroll;
    @ManyToOne @JoinColumn(name="supersedes_id") private Payslip supersedes;
    @Column(name="version_number",nullable=false) private int version=1;
    @Column(name="payslip_number",nullable=false,unique=true) private String payslipNumber;
    @Lob @Column(nullable=false) private String snapshot;
    @Lob @Column(name="pdf_data",nullable=false) private byte[] pdfData;
    @Column(nullable=false) private LocalDateTime generatedAt=LocalDateTime.now();
    public Long getId(){return id;} public Employee getEmployee(){return employee;} public void setEmployee(Employee v){employee=v;} public EmployeePayroll getEmployeePayroll(){return employeePayroll;} public void setEmployeePayroll(EmployeePayroll v){employeePayroll=v;}
    public int getVersion(){return version;} public void setVersion(int v){version=v;} public String getPayslipNumber(){return payslipNumber;} public void setPayslipNumber(String v){payslipNumber=v;}
    public Payslip getSupersedes(){return supersedes;} public void setSupersedes(Payslip v){supersedes=v;}
    public String getSnapshot(){return snapshot;} public void setSnapshot(String v){snapshot=v;} public byte[] getPdfData(){return pdfData;} public void setPdfData(byte[] v){pdfData=v;} public LocalDateTime getGeneratedAt(){return generatedAt;}
}
