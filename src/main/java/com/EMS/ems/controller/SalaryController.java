
package com.EMS.ems.controller;

import com.EMS.ems.dto.*;
import com.EMS.ems.service.SalaryOperations;
import com.EMS.ems.dto.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/salary")
public class SalaryController {

    private final SalaryOperations salaryService;

    public SalaryController(SalaryOperations salaryService) {
        this.salaryService = salaryService;
    }

    @PutMapping("/admin/structure/{employeeId}")
    public ResponseEntity<?> saveSalary(
            @PathVariable Long employeeId,
            @Valid @RequestBody SalaryStructureRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                200, "Salary structure saved",
                salaryService.saveSalary(employeeId, request)));
    }

    @GetMapping("/admin/structure/{employeeId}")
    public ResponseEntity<?> getSalary(@PathVariable Long employeeId) {
        return ResponseEntity.ok(ApiResponse.success(
                200, "Salary structure retrieved",
                salaryService.getSalary(employeeId)));
    }

    @PostMapping("/admin/payroll/{employeeId}")
    public ResponseEntity<?> generatePayroll(
            @PathVariable Long employeeId,
            @Valid @RequestBody PayrollRequest request) {
        return ResponseEntity.ok(ApiResponse.success(
                200, "Payroll generated",
                salaryService.generatePayroll(employeeId, request)));
    }

    @GetMapping("/admin/payroll/{year}/{month}")
    public ResponseEntity<?> monthlyPayroll(
            @PathVariable Integer year,
            @PathVariable Integer month) {
        return ResponseEntity.ok(ApiResponse.success(
                200, "Monthly payroll retrieved",
                salaryService.getMonthlyPayroll(year, month)));
    }

    @GetMapping("/me/structure")
    public ResponseEntity<?> mySalary(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(
                200, "Salary structure retrieved",
                salaryService.getSalaryByUsername(authentication.getName())));
    }

    @GetMapping("/me/payroll")
    public ResponseEntity<?> myPayroll(Authentication authentication) {
        return ResponseEntity.ok(ApiResponse.success(
                200, "Payroll history retrieved",
                salaryService.getEmployeePayrollByUsername(authentication.getName())));
    }
}
