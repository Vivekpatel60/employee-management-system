package com.EMS.ems.service;
import com.EMS.ems.dto.PayrollResponse;
import com.EMS.ems.entity.*;
import org.springframework.stereotype.Component;
@Component
class LegacyPayrollResponseMapper {    PayrollResponse toResponse(PayrollRecord record) {
        Employee employee = record.getEmployee();
        String name = ((employee.getFirstName() == null ? "" : employee.getFirstName()) + " "
                + (employee.getLastName() == null ? "" : employee.getLastName())).trim();
        return new PayrollResponse(record.getId(), employee.getId(), employee.getUsername(), name,
                record.getPayrollYear(), record.getPayrollMonth(), record.getWorkingDays(),
                record.getUnpaidLeaveDays(), record.getBasic(), record.getHra(), record.getConveyance(),
                record.getSpecialAllowance(), record.getGross(), record.getPfPercentage(),
                record.getTdsPercentage(), record.getPfDeduction(), record.getTdsDeduction(),
                record.getUnpaidLeaveDeduction(), record.getNetSalary(), record.getGeneratedAt());
    }
}
