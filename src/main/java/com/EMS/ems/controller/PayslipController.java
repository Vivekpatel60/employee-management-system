
package com.EMS.ems.controller;

import com.EMS.ems.service.PayslipPdfService;

import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/salary")
public class PayslipController {

    private final PayslipPdfService payslipService;

    public PayslipController(PayslipPdfService payslipService) {
        this.payslipService = payslipService;
    }

    /*
     * Employee downloads their own payslip.
     */
    @GetMapping("/me/payslips/{payrollId}")
    public ResponseEntity<byte[]> downloadMyPayslip(
            @PathVariable Long payrollId,
            Authentication authentication) {

        byte[] pdf = payslipService.generateEmployeePayslip(
                authentication.getName(),
                payrollId
        );

        return pdfResponse(
                pdf,
                "salary-slip-" + payrollId + ".pdf"
        );
    }

    /*
     * Admin/Superuser downloads a selected employee's payslip.
     */
    @GetMapping("/admin/employees/{employeeId}/payslips/{payrollId}")
    public ResponseEntity<byte[]> downloadEmployeePayslip(
            @PathVariable Long employeeId,
            @PathVariable Long payrollId) {

        byte[] pdf = payslipService.generateAdminPayslip(
                employeeId,
                payrollId
        );

        return pdfResponse(
                pdf,
                "salary-slip-" + employeeId + "-" + payrollId + ".pdf"
        );
    }

    private ResponseEntity<byte[]> pdfResponse(
            byte[] pdf,
            String filename) {

        HttpHeaders headers = new HttpHeaders();

        headers.setContentType(MediaType.APPLICATION_PDF);

        headers.setContentDisposition(
                ContentDisposition.attachment()
                        .filename(filename)
                        .build()
        );

        headers.setContentLength(pdf.length);

        headers.setCacheControl("no-store");

        return ResponseEntity.ok()
                .headers(headers)
                .body(pdf);
    }
}
