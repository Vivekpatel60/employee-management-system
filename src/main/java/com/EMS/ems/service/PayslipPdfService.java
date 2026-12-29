
package com.EMS.ems.service;

import com.EMS.ems.entity.Employee;
import com.EMS.ems.entity.PayrollRecord;
import com.EMS.ems.repository.EmployeeRepository;
import com.EMS.ems.repository.PayrollRecordRepository;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;

@Service
public class PayslipPdfService {

    private final EmployeeRepository employeeRepository;
    private final PayrollRecordRepository payrollRepository;

    public PayslipPdfService(
            EmployeeRepository employeeRepository,
            PayrollRecordRepository payrollRepository) {
        this.employeeRepository = employeeRepository;
        this.payrollRepository = payrollRepository;
    }

    @Transactional(readOnly = true)
    public byte[] generateEmployeePayslip(
            String username,
            Long payrollId) {

        Employee employee = employeeRepository
                .findByUsernameIgnoreCase(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));

        PayrollRecord payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payroll record not found"));

        if (!payroll.getEmployee().getId().equals(employee.getId())) {
            throw new IllegalArgumentException(
                    "You are not authorized to download this payslip");
        }

        return generatePdf(payroll);
    }

    @Transactional(readOnly = true)
    public byte[] generateAdminPayslip(
            Long employeeId,
            Long payrollId) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));

        PayrollRecord payroll = payrollRepository.findById(payrollId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Payroll record not found"));

        if (!payroll.getEmployee().getId().equals(employee.getId())) {
            throw new IllegalArgumentException(
                    "Payroll record does not belong to this employee");
        }

        return generatePdf(payroll);
    }

    private byte[] generatePdf(PayrollRecord payroll) {

        Employee employee = payroll.getEmployee();

        String employeeName = (
                safe(employee.getFirstName()) + " "
                        + safe(employee.getLastName())
        ).trim();

        String monthName = java.time.Month.of(
                payroll.getPayrollMonth()
        ).name();

        try (PDDocument document = new PDDocument();
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);

            PDType1Font regular = new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA);

            PDType1Font bold = new PDType1Font(
                    Standard14Fonts.FontName.HELVETICA_BOLD);

            try (PDPageContentStream content =
                         new PDPageContentStream(document, page)) {

                float left = 55;
                float y = 780;

                write(content, bold, 21, left, y,
                        "EMPLOYEE MANAGEMENT SYSTEM");

                y -= 30;

                write(content, bold, 17, left, y,
                        "SALARY SLIP");

                y -= 25;

                write(content, regular, 11, left, y,
                        "Payroll Period: " + monthName + " "
                                + payroll.getPayrollYear());

                y -= 20;

                write(content, regular, 10, left, y,
                        "Generated: " + (
                                payroll.getGeneratedAt() == null
                                        ? "N/A"
                                        : payroll.getGeneratedAt().format(
                                        DateTimeFormatter.ofPattern(
                                                "dd-MM-yyyy HH:mm"))
                        ));

                y -= 35;

                write(content, bold, 12, left, y, "EMPLOYEE DETAILS");
                y -= 20;

                write(content, regular, 11, left, y,
                        "Employee ID: " + employee.getId());

                y -= 17;

                write(content, regular, 11, left, y,
                        "Username: " + safe(employee.getUsername()));

                y -= 17;

                write(content, regular, 11, left, y,
                        "Employee Name: " + employeeName);

                y -= 17;

                write(content, regular, 11, left, y,
                        "Working Days: " + payroll.getWorkingDays());

                y -= 17;

                write(content, regular, 11, left, y,
                        "Unpaid Leave Days: " + payroll.getUnpaidLeaveDays());

                y -= 35;

                write(content, bold, 12, left, y, "EARNINGS");
                y -= 22;

                y = writeAmount(content, regular, left, y,
                        "Basic Salary", payroll.getBasic());

                y = writeAmount(content, regular, left, y,
                        "House Rent Allowance (HRA)", payroll.getHra());

                y = writeAmount(content, regular, left, y,
                        "Conveyance Allowance", payroll.getConveyance());

                y = writeAmount(content, regular, left, y,
                        "Special Allowance", payroll.getSpecialAllowance());

                y = writeAmount(content, bold, left, y,
                        "Gross Earnings", payroll.getGross());

                y -= 20;

                write(content, bold, 12, left, y, "DEDUCTIONS");
                y -= 22;

                y = writeAmount(content, regular, left, y,
                        "Provident Fund ("
                                + payroll.getPfPercentage() + "%)",
                        payroll.getPfDeduction());

                y = writeAmount(content, regular, left, y,
                        "TDS ("
                                + payroll.getTdsPercentage() + "%)",
                        payroll.getTdsDeduction());

                y = writeAmount(content, regular, left, y,
                        "Unpaid Leave Deduction",
                        payroll.getUnpaidLeaveDeduction());

                y -= 20;

                write(content, bold, 15, left, y,
                        "NET SALARY: INR "
                                + money(payroll.getNetSalary()));

                y -= 45;

                write(content, regular, 9, left, y,
                        "This is a computer-generated salary slip.");

                y -= 14;

                write(content, regular, 9, left, y,
                        "For any payroll queries, please contact your HR/Admin.");

            }

            document.save(output);
            return output.toByteArray();

        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Unable to generate salary slip PDF", exception);
        }
    }

    private float writeAmount(
            PDPageContentStream content,
            PDType1Font font,
            float x,
            float y,
            String label,
            BigDecimal amount) throws IOException {

        write(content, font, 11, x, y, label);

        String value = "INR " + money(amount);

        float valueWidth = font.getStringWidth(value) / 1000 * 11;

        write(content, font, 11,
                540 - valueWidth, y, value);

        return y - 19;
    }

    private void write(
            PDPageContentStream content,
            PDType1Font font,
            float size,
            float x,
            float y,
            String value) throws IOException {

        content.beginText();
        content.setFont(font, size);
        content.newLineAtOffset(x, y);
        content.showText(pdfSafe(value));
        content.endText();
    }

    private String money(BigDecimal value) {
        return value == null
                ? "0.00"
                : value.setScale(2, java.math.RoundingMode.HALF_UP)
                .toPlainString();
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }

    private String pdfSafe(String value) {
        if (value == null) {
            return "";
        }

        return value.replaceAll("[^\\x20-\\x7E]", "?");
    }
}
