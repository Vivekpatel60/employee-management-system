package com.EMS.ems.service;

import com.EMS.ems.dto.AttendanceMarkRequest;
import com.EMS.ems.dto.AttendanceResponse;
import com.EMS.ems.dto.CalendarDayResponse;
import com.EMS.ems.dto.MonthlyCalendarRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/** Compatibility facade for the calendar and attendance use cases. */
@Service
public class AttendanceManagementService {
    private final CompanyCalendarService calendarService;
    private final AttendanceRecordService attendanceService;

    public AttendanceManagementService(
            CompanyCalendarService calendarService,
            AttendanceRecordService attendanceService) {
        this.calendarService = calendarService;
        this.attendanceService = attendanceService;
    }

    public List<CalendarDayResponse> configureMonthlyCalendar(
            int year, int month, MonthlyCalendarRequest request) {
        return calendarService.configureMonthlyCalendar(year, month, request);
    }

    public List<CalendarDayResponse> getMonthlyCalendar(int year, int month) {
        return calendarService.getMonthlyCalendar(year, month);
    }

    public AttendanceResponse markAttendance(
            Long employeeId, LocalDate date, String adminUsername, AttendanceMarkRequest request) {
        return attendanceService.markAttendance(employeeId, date, adminUsername, request);
    }

    public List<AttendanceResponse> getMonthlyAttendance(int year, int month) {
        return attendanceService.getMonthlyAttendance(year, month);
    }

    public List<AttendanceResponse> getMyMonthlyAttendance(String username, int year, int month) {
        return attendanceService.getMyMonthlyAttendance(username, year, month);
    }
}
