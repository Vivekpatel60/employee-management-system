package com.EMS.ems.payroll.repository;
import com.EMS.ems.entity.Employee; import com.EMS.ems.payroll.entity.PayrollAdjustment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface PayrollAdjustmentRepository extends JpaRepository<PayrollAdjustment,Long> { List<PayrollAdjustment> findByEmployeeAndYearAndMonthAndStatus(Employee employee,int year,int month,PayrollAdjustment.Status status); }
