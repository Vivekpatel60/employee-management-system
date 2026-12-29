package com.EMS.ems.payroll.service;

import com.EMS.ems.entity.*;
import com.EMS.ems.exception.BusinessRuleViolationException;
import com.EMS.ems.payroll.dto.AttendanceInput;
import com.EMS.ems.repository.AttendanceRecordRepository;
import com.EMS.ems.repository.CompanyCalendarDayRepository;
import com.EMS.ems.repository.LeaveApplicationRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
class PayrollAttendanceService {
    private final AttendanceRecordRepository attendanceRecords;
    private final CompanyCalendarDayRepository calendar;
    private final LeaveApplicationRepository leaves;

    PayrollAttendanceService(AttendanceRecordRepository attendanceRecords, CompanyCalendarDayRepository calendar, LeaveApplicationRepository leaves) {
        this.attendanceRecords = attendanceRecords;
        this.calendar = calendar;
        this.leaves = leaves;
    }

    int configuredWorkingDays(LocalDate start, LocalDate end) {
        int workingDays = (int) calendar.countByCalendarDateBetweenAndWorkingDayTrue(start, end);
        if (workingDays <= 0) {
            throw new BusinessRuleViolationException("Configure the company calendar for this month before calculating payroll.");
        }
        return workingDays;
    }

    AttendanceInput resolve(Employee employee, LocalDate start, LocalDate end, AttendanceInput supplied, int configuredWorkingDays) {
        AttendanceInput attendance = supplied;
        if (attendance == null) {
            long recorded = attendanceRecords.countByEmployee_IdAndAttendanceDateBetween(employee.getId(), start, end);
            if (recorded < configuredWorkingDays) {
                throw new BusinessRuleViolationException("Attendance is incomplete for employee " + employee.getUsername() + "; complete attendance or submit reviewed payroll days.");
            }
            int present = (int) attendanceRecords.countByEmployee_IdAndAttendanceDateBetweenAndStatus(employee.getId(), start, end, AttendanceStatus.PRESENT);
            int absent = (int) attendanceRecords.countByEmployee_IdAndAttendanceDateBetweenAndStatus(employee.getId(), start, end, AttendanceStatus.ABSENT);
            int halfDay = (int) attendanceRecords.countByEmployee_IdAndAttendanceDateBetweenAndStatus(employee.getId(), start, end, AttendanceStatus.HALF_DAY);
            List<LeaveApplication> approved = leaves.findByEmployee_IdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(employee.getId(), LeaveStatus.APPROVED, end, start);
            int paid = approved.stream().mapToInt(x -> x.getPaidLeaveDays() == null ? 0 : x.getPaidLeaveDays()).sum();
            int unpaid = approved.stream().mapToInt(x -> x.getUnpaidLeaveDays() == null ? 0 : x.getUnpaidLeaveDays()).sum();
            attendance = new AttendanceInput(configuredWorkingDays, present, paid, unpaid + absent + halfDay);
        }
        if (attendance.workingDays() != configuredWorkingDays || attendance.presentDays() + attendance.paidLeaveDays() + attendance.unpaidLeaveDays() != attendance.workingDays()) {
            throw new BusinessRuleViolationException("Attendance day counts must account for every configured working day for employee " + employee.getUsername() + ".");
        }
        return attendance;
    }
}