package com.EMS.ems.payroll.repository;
import com.EMS.ems.entity.Employee; import com.EMS.ems.payroll.entity.EmployeeIncentive; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface EmployeeIncentiveRepository extends JpaRepository<EmployeeIncentive,Long> { List<EmployeeIncentive> findByEmployeeAndYearAndMonthAndStatus(Employee employee,int year,int month,EmployeeIncentive.Status status); }
