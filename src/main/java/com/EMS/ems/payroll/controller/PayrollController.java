package com.EMS.ems.payroll.controller;

import com.EMS.ems.dto.ApiResponse;
import com.EMS.ems.payroll.dto.*;
import com.EMS.ems.payroll.entity.*;
import com.EMS.ems.payroll.service.PayrollService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class PayrollController {
    private final PayrollService service;

    public PayrollController(PayrollService service) {
        this.service = service;
    }

    @GetMapping("/salary-structures")
    public ApiResponse<List<Map<String, Object>>> structures(Authentication auth) {
        service.requirePayrollReadPermission(auth);
        List<Map<String, Object>> result = service.structures().stream().map(s -> structureMap(s)).toList();
        return ok("Salary structures", result);
    }

    @PostMapping("/salary-structures")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createStructure(@Valid @RequestBody StructureInput input) {
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Salary structure created", structureMap(service.createStructure(input))));
    }

    @PutMapping("/salary-structures/{id}")
    public ApiResponse<Map<String, Object>> updateStructure(@PathVariable long id, @Valid @RequestBody StructureInput input) {
        return ok("Salary structure updated", structureMap(service.updateStructure(id, input)));
    }

    @PostMapping("/salary-revisions")
    public ResponseEntity<ApiResponse<Map<String, Object>>> assign(@Valid @RequestBody RevisionInput input) {
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Salary revision assigned", revisionMap(service.assignRevision(input))));
    }

    @GetMapping("/salary-revisions")
    public ApiResponse<List<Map<String, Object>>> revisions(@RequestParam long employeeId, Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return ok("Salary revisions", service.revisions(employeeId).stream().map(this::revisionMap).toList());
    }

    @GetMapping("/salary/me")
    public ApiResponse<Map<String, Object>> mySalary(Authentication auth) {
        return ok("My salary", service.mySalary(auth.getName()));
    }

    @PutMapping("/payroll/profiles/{employeeId}")
    public ApiResponse<Map<String, Object>> profile(@PathVariable long employeeId, @Valid @RequestBody PayrollProfileInput input) {
        return ok("Payroll profile saved", profileMap(service.saveProfile(employeeId, input)));
    }

    @GetMapping("/payroll/profiles/{employeeId}")
    public ApiResponse<Map<String, Object>> getProfile(@PathVariable long employeeId, Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return ok("Payroll profile", service.profile(employeeId).map(this::profileMap).orElse(Map.of()));
    }

    @GetMapping("/payroll/statutory-policies")
    public ApiResponse<List<Map<String, Object>>> statutoryPolicies(Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return ok("Statutory policies", service.statutoryPolicies().stream().map(this::policyMap).toList());
    }

    @PostMapping("/payroll/statutory-policies")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createPolicy(@Valid @RequestBody StatutoryPolicyInput input, Authentication auth) {
        StatutoryPolicy policy = service.createPolicy(input, auth.getName());
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Statutory policy version saved", policyMap(policy)));
    }

    @PostMapping("/payroll/incentives")
    public ResponseEntity<ApiResponse<Map<String, Object>>> incentive(@Valid @RequestBody IncentiveInput input) {
        EmployeeIncentive i = service.createIncentive(input);
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Incentive submitted for approval", incentiveMap(i)));
    }

    @PostMapping("/payroll/incentives/{id}/approve")
    public ApiResponse<Map<String, Object>> approveIncentive(@PathVariable long id) {
        return ok("Incentive approved", incentiveMap(service.approveIncentive(id)));
    }

    @PostMapping("/payroll/adjustments")
    public ResponseEntity<ApiResponse<Map<String, Object>>> adjustment(@Valid @RequestBody AdjustmentInput input) {
        PayrollAdjustment a = service.createAdjustment(input);
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Adjustment submitted for approval", adjustmentMap(a)));
    }

    @PostMapping("/payroll/adjustments/{id}/approve")
    public ApiResponse<Map<String, Object>> approveAdjustment(@PathVariable long id) {
        return ok("Adjustment approved", adjustmentMap(service.approveAdjustment(id)));
    }

    @PostMapping("/payroll/runs")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createRun(@Valid @RequestBody RunInput input, Authentication auth) {
        PayrollRun r = service.createRun(input, auth.getName());
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Payroll run created", runMap(r)));
    }

    @GetMapping("/payroll/runs")
    public ApiResponse<List<Map<String, Object>>> runs(Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return ok("Payroll runs", service.allRuns().stream().map(this::runMap).toList());
    }

    @GetMapping("/payroll/runs/{id}")
    public ApiResponse<Map<String, Object>> getRun(@PathVariable long id, Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return ok("Payroll run", runMap(service.getRun(id)));
    }

    @GetMapping("/payroll/runs/{id}/employees")
    public ApiResponse<List<PayrollView>> runEmployees(@PathVariable long id, Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return ok("Payroll employees", service.runEmployees(id));
    }

    @GetMapping("/payroll/employees/{id}")
    public ApiResponse<PayrollView> employeePayroll(@PathVariable long id, Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return ok("Employee payroll", service.payrollEmployee(id));
    }

    @PostMapping("/payroll/runs/{id}/calculate")
    public ApiResponse<List<PayrollView>> calculate(@PathVariable long id, @Valid @RequestBody(required = false) RunCalculationInput input) {
        return ok("Payroll calculated", service.calculate(id, input));
    }

    @PostMapping("/payroll/runs/{id}/approve")
    public ApiResponse<Map<String, Object>> approve(@PathVariable long id, Authentication auth) {
        return ok("Payroll approved", runMap(service.approve(id, auth.getName())));
    }

    @PostMapping("/payroll/payments/{employeePayrollId}")
    public ApiResponse<PayrollView> payment(@PathVariable long employeePayrollId, @Valid @RequestBody PaymentInput input, Authentication auth) {
        return ok("Payment recorded", service.recordPayment(employeePayrollId, input, auth.getName()));
    }

    @GetMapping("/payroll/payments")
    public ApiResponse<List<PaymentView>> payments(@RequestParam long employeePayrollId, Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return ok("Payroll payments", service.paymentViews(employeePayrollId));
    }

    @PostMapping("/payroll/runs/{id}/close")
    public ApiResponse<Map<String, Object>> close(@PathVariable long id, Authentication auth) {
        return ok("Payroll closed", runMap(service.close(id, auth.getName())));
    }

    @GetMapping("/payslips")
    public ApiResponse<List<PayslipView>> payslips(Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return ok("Payslips", service.allPayslips());
    }

    @PostMapping("/payslips/generate")
    public ResponseEntity<ApiResponse<PayslipView>> generate(@RequestParam long employeePayrollId) {
        Payslip p = service.generatePayslip(employeePayrollId);
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Payslip generated", service.payslipView(p)));
    }

    @PostMapping("/payslips/{id}/correct")
    public ResponseEntity<ApiResponse<PayslipView>> correct(@PathVariable long id, @RequestBody Map<String, String> body) {
        Payslip p = service.correctPayslip(id, body.get("reason"));
        return ResponseEntity.status(201).body(ApiResponse.success(201, "Corrected payslip generated", service.payslipView(p)));
    }

    @GetMapping("/payslips/my")
    public ApiResponse<List<PayslipView>> mine(@RequestParam(required = false) Integer year, Authentication auth) {
        return ok("My salary slips", service.myPayslips(auth.getName(), year));
    }

    @GetMapping("/payslips/my/year/{year}")
    public ApiResponse<List<PayslipView>> mineYear(@PathVariable int year, Authentication auth) {
        return ok("My yearly salary history", service.myPayslips(auth.getName(), year));
    }

    @GetMapping("/payslips/my/{id}")
    public ApiResponse<PayslipView> mineOne(@PathVariable long id, Authentication auth) {
        Payslip p = service.myPayslip(id, auth.getName());
        return ok("Payslip", service.myPayslips(auth.getName(), p.getEmployeePayroll().getPayrollRun().getYear()).stream().filter(v -> v.id().equals(id)).findFirst().orElseThrow());
    }

    @GetMapping(value = "/payslips/my/{id}/download", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadMine(@PathVariable long id, Authentication auth) {
        return download(service.myPayslip(id, auth.getName()));
    }

    @GetMapping(value = "/payslips/{id}/download", produces = MediaType.APPLICATION_PDF_VALUE)
    public ResponseEntity<byte[]> downloadAny(@PathVariable long id, Authentication auth) {
        service.requirePayrollReadPermission(auth);
        return download(service.adminPayslip(id));
    }

    private ResponseEntity<byte[]> download(Payslip p) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + p.getPayslipNumber() + ".pdf\"").header(HttpHeaders.CACHE_CONTROL, "no-store").body(p.getPdfData());
    }

    private <T> ApiResponse<T> ok(String message, T value) {
        return ApiResponse.success(200, message, value);
    }

    private Map<String, Object> runMap(PayrollRun r) {
        return Map.of("id", r.getId(), "year", r.getYear(), "month", r.getMonth(), "status", r.getStatus().name(), "createdBy", r.getCreatedBy());
    }

    private Map<String, Object> revisionMap(SalaryRevision r) {
        return Map.of("id", r.getId(), "employeeId", r.getEmployee().getId(), "salaryStructureId", r.getSalaryStructure().getId(), "annualCtc", r.getAnnualCtc(), "monthlyCtc", r.getMonthlyCtc(), "effectiveFrom", r.getEffectiveFrom(), "effectiveTo", r.getEffectiveTo() == null ? "" : r.getEffectiveTo(), "reason", r.getReason() == null ? "" : r.getReason());
    }

    private Map<String, Object> structureMap(SalaryStructure s) {
        return Map.of("id", s.getId(), "name", s.getName(), "currency", s.getCurrency(), "annualCtc", s.getAnnualCtc(), "monthlyCtc", s.getMonthlyCtc(), "active", s.isActive(), "components", s.getItems().stream().map(i -> Map.of("code", i.getComponent().getCode(), "name", i.getComponent().getName(), "category", i.getComponent().getCategory().name(), "amount", i.getMonthlyAmount())).toList());
    }

    private Map<String, Object> incentiveMap(EmployeeIncentive i) {
        return Map.of("id", i.getId(), "employeeId", i.getEmployee().getId(), "year", i.getYear(), "month", i.getMonth(), "ratingStars", i.getRatingStars(), "percentage", i.getPercentage(), "amount", i.getAmount(), "status", i.getStatus().name());
    }

    private Map<String, Object> adjustmentMap(PayrollAdjustment a) {
        return Map.of("id", a.getId(), "employeeId", a.getEmployee().getId(), "year", a.getYear(), "month", a.getMonth(), "componentCode", a.getComponentCode(), "category", a.getCategory().name(), "amount", a.getAmount(), "reason", a.getReason(), "status", a.getStatus().name());
    }

    private Map<String, Object> profileMap(PayrollEmployeeProfile p) {
        return Map.of("employeeId", p.getEmployee().getId(), "employeeCode", p.getEmployeeCode(), "department", p.getDepartment() == null ? "" : p.getDepartment(), "designation", p.getDesignation() == null ? "" : p.getDesignation(), "joiningDate", p.getJoiningDate() == null ? "" : p.getJoiningDate(), "jurisdictionCode", p.getJurisdictionCode(), "maskedBankAccount", p.getBankAccountLastFour() == null ? "" : "****" + p.getBankAccountLastFour());
    }

    private Map<String, Object> policyMap(StatutoryPolicy p) {
        return Map.ofEntries(Map.entry("id", p.getId()), Map.entry("policyCode", p.getPolicyCode()), Map.entry("componentName", p.getComponentName()), Map.entry("jurisdictionCode", p.getJurisdictionCode()), Map.entry("tierCode", p.getTierCode()), Map.entry("ruleVersion", p.getRuleVersion()), Map.entry("sourceReference", p.getSourceReference()), Map.entry("effectiveFrom", p.getEffectiveFrom()), Map.entry("effectiveTo", p.getEffectiveTo() == null ? "" : p.getEffectiveTo()), Map.entry("wageBasis", p.getWageBasis().name()), Map.entry("calculationMode", p.getCalculationMode().name()), Map.entry("employeeRate", p.getEmployeeRate()), Map.entry("employerRate", p.getEmployerRate()), Map.entry("employeeFixed", p.getEmployeeFixed()), Map.entry("employerFixed", p.getEmployerFixed()), Map.entry("contributionWageCap", p.getContributionWageCap() == null ? java.math.BigDecimal.ZERO : p.getContributionWageCap()), Map.entry("eligibilityWageFloor", p.getEligibilityWageFloor() == null ? java.math.BigDecimal.ZERO : p.getEligibilityWageFloor()), Map.entry("eligibilityWageCeiling", p.getEligibilityWageCeiling() == null ? java.math.BigDecimal.ZERO : p.getEligibilityWageCeiling()), Map.entry("active", p.isActive()), Map.entry("createdBy", p.getCreatedBy()));
    }
}
