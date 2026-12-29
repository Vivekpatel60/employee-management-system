package com.EMS.ems.payroll.repository;
import com.EMS.ems.entity.Employee; import com.EMS.ems.payroll.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface PayslipRepository extends JpaRepository<Payslip,Long> { List<Payslip> findByEmployeeOrderByGeneratedAtDesc(Employee employee); Optional<Payslip> findByIdAndEmployee(Long id,Employee employee); Optional<Payslip> findFirstByEmployeePayrollOrderByVersionDesc(EmployeePayroll payroll); }
