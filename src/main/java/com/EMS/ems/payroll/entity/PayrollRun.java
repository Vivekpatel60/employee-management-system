package com.EMS.ems.payroll.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity @Table(name="payroll_runs",uniqueConstraints=@UniqueConstraint(name="uk_payroll_period",columnNames={"period_year","period_month"}))
public class PayrollRun {
    public enum Status { DRAFT, CALCULATED, APPROVED, PROCESSING, PAID, CLOSED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="period_year",nullable=false) private int year;
    @Column(name="period_month",nullable=false) private int month;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=20) private Status status=Status.DRAFT;
    @Column(nullable=false) private String createdBy;
    private String approvedBy; private LocalDateTime approvedAt; private LocalDateTime closedAt;
    @Version private long version;
    @OneToMany(mappedBy="payrollRun",cascade=CascadeType.ALL) private List<EmployeePayroll> employees=new ArrayList<>();
    public Long getId(){return id;} public int getYear(){return year;} public void setYear(int v){year=v;} public int getMonth(){return month;} public void setMonth(int v){month=v;}
    public Status getStatus(){return status;} public void setStatus(Status v){status=v;} public String getCreatedBy(){return createdBy;} public void setCreatedBy(String v){createdBy=v;}
    public String getApprovedBy(){return approvedBy;} public void setApprovedBy(String v){approvedBy=v;} public LocalDateTime getApprovedAt(){return approvedAt;} public void setApprovedAt(LocalDateTime v){approvedAt=v;}
    public LocalDateTime getClosedAt(){return closedAt;} public void setClosedAt(LocalDateTime v){closedAt=v;} public long getVersion(){return version;} public List<EmployeePayroll> getEmployees(){return employees;}
}
