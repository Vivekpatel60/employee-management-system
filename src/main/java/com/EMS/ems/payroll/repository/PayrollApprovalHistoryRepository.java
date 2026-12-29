package com.EMS.ems.payroll.repository;
import com.EMS.ems.payroll.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface PayrollApprovalHistoryRepository extends JpaRepository<PayrollApprovalHistory,Long> { List<PayrollApprovalHistory> findByPayrollRunOrderByActionAtAsc(PayrollRun run); }
