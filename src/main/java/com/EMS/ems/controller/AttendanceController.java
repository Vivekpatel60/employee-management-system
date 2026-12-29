
package com.EMS.ems.controller;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.dto.CalendarDayResponse;
import com.EMS.ems.dto.MonthlyCalendarRequest;
import com.EMS.ems.dto.AttendanceResponse;
import com.EMS.ems.dto.AttendanceMarkRequest;
import com.EMS.ems.service.AttendanceManagementService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceManagementService attendanceService;

    public AttendanceController(
            AttendanceManagementService attendanceService
    ) {
        this.attendanceService = attendanceService;
    }

    // Admin: Configure the company's monthly working calendar
    @PutMapping("/admin/calendar/{year}/{month}")
    public ResponseEntity<ApiResponse<List<CalendarDayResponse>>>
    configureCalendar(
            @PathVariable int year,
            @PathVariable int month,
            @Valid @RequestBody MonthlyCalendarRequest request
    ) {
        List<CalendarDayResponse> result =
                attendanceService.configureMonthlyCalendar(
                        year,
                        month,
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Monthly company calendar configured successfully.",
                        result
                )
        );
    }

    // Retrieve the company's monthly calendar
    @GetMapping("/calendar/{year}/{month}")
    public ResponseEntity<ApiResponse<List<CalendarDayResponse>>>
    getCalendar(
            @PathVariable int year,
            @PathVariable int month
    ) {
        List<CalendarDayResponse> result =
                attendanceService.getMonthlyCalendar(year, month);

        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Monthly calendar retrieved successfully.",
                        result
                )
        );
    }

    // Admin: Mark or update an employee's attendance
    @PutMapping("/admin/records/{employeeId}/{date}")
    public ResponseEntity<ApiResponse<AttendanceResponse>>
    markAttendance(
            @PathVariable Long employeeId,
            @PathVariable LocalDate date,
            @Valid @RequestBody AttendanceMarkRequest request,
            Authentication authentication
    ) {
        AttendanceResponse result =
                attendanceService.markAttendance(
                        employeeId,
                        date,
                        authentication.getName(),
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Attendance saved successfully.",
                        result
                )
        );
    }

    // Admin: Retrieve all employees' attendance for a month
    @GetMapping("/admin/records/{year}/{month}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>>
    getMonthlyAttendance(
            @PathVariable int year,
            @PathVariable int month
    ) {
        List<AttendanceResponse> result =
                attendanceService.getMonthlyAttendance(year, month);

        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Monthly attendance retrieved successfully.",
                        result
                )
        );
    }

    // Employee: Retrieve own monthly attendance
    @GetMapping("/me/{year}/{month}")
    public ResponseEntity<ApiResponse<List<AttendanceResponse>>>
    getMyAttendance(
            @PathVariable int year,
            @PathVariable int month,
            Authentication authentication
    ) {
        List<AttendanceResponse> result =
                attendanceService.getMyMonthlyAttendance(
                        authentication.getName(),
                        year,
                        month
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        200,
                        "Your monthly attendance retrieved successfully.",
                        result
                )
        );
    }
}
