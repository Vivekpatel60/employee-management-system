package com.EMS.ems.payroll.repository;
import com.EMS.ems.entity.Employee; import com.EMS.ems.payroll.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface EmployeePayrollRepository extends JpaRepository<EmployeePayroll,Long> { List<EmployeePayroll> findByPayrollRunOrderByEmployeeId(PayrollRun run); Optional<EmployeePayroll> findByIdAndEmployee(Long id,Employee employee); }
