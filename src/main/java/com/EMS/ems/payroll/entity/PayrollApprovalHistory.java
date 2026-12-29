package com.EMS.ems.payroll.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity @Table(name="payroll_approval_history",indexes=@Index(name="ix_payroll_approval_run_time",columnList="payroll_run_id,action_at"))
public class PayrollApprovalHistory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(optional=false) @JoinColumn(name="payroll_run_id",nullable=false) private PayrollRun payrollRun;
    @Column(nullable=false) private String actor; @Column(nullable=false,length=24) private String action;
    @Column(length=30) private String previousStatus; @Column(nullable=false,length=30) private String newStatus;
    @Column(name="action_at",nullable=false) private LocalDateTime actionAt=LocalDateTime.now();
    @Column(length=500) private String comment;
    public Long getId(){return id;} public PayrollRun getPayrollRun(){return payrollRun;} public void setPayrollRun(PayrollRun v){payrollRun=v;} public String getActor(){return actor;} public void setActor(String v){actor=v;}
    public String getAction(){return action;} public void setAction(String v){action=v;} public String getPreviousStatus(){return previousStatus;} public void setPreviousStatus(String v){previousStatus=v;} public String getNewStatus(){return newStatus;} public void setNewStatus(String v){newStatus=v;} public LocalDateTime getActionAt(){return actionAt;} public String getComment(){return comment;} public void setComment(String v){comment=v;}
}
