package com.EMS.ems.payroll.service;

import com.EMS.ems.payroll.entity.EmployeePayroll;
import com.EMS.ems.payroll.entity.PayrollLineItem;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.apache.pdfbox.pdmodel.graphics.image.LosslessFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class PayrollSnapshotPdfService {
    @Value("${app.payroll.company-name:Employee Management System}")
    private String companyName;
    @Value("${app.payroll.company-address:Company address not configured}")
    private String companyAddress;
    @Value("${app.payroll.company-logo-path:}")
    private String companyLogoPath;

    public byte[] render(String number, EmployeePayroll p, String paymentStatus, String paymentDate) {
        try (PDDocument document = new PDDocument(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            PDPage page = new PDPage(PDRectangle.A4);
            document.addPage(page);
            PDType1Font bold = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
            PDType1Font regular = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
            try (PDPageContentStream c = new PDPageContentStream(document, page)) {
                c.beginText();
                c.setFont(bold, 18);
                c.newLineAtOffset(48, 790);
                c.showText(safe(companyName));
                c.endText();
                if (companyLogoPath != null && !companyLogoPath.isBlank() && Files.isRegularFile(Path.of(companyLogoPath))) {
                    var image = ImageIO.read(Path.of(companyLogoPath).toFile());
                    if (image != null) c.drawImage(LosslessFactory.createFromImage(document, image), 470, 750, 72, 48);
                }
                text(c, regular, 9, 48, 774, safe(companyAddress));
                text(c, bold, 14, 48, 742, "SALARY SLIP  |  " + number);
                String employeeName = safe(p.getEmployee().getFirstName() + " " + p.getEmployee().getLastName());
                text(c, regular, 10, 48, 716, "Employee: " + employeeName + "   Employee ID: " + safe(p.getEmployeeCodeSnapshot() == null ? String.valueOf(p.getEmployee().getId()) : p.getEmployeeCodeSnapshot()));
                text(c, regular, 9, 48, 699, "Department: " + safe(p.getDepartmentSnapshot()) + "   Designation: " + safe(p.getDesignationSnapshot()));
                text(c, regular, 9, 48, 682, "Joining date: " + (p.getJoiningDateSnapshot() == null ? "Not configured" : p.getJoiningDateSnapshot()) + "   Bank account: " + safe(p.getMaskedBankAccountSnapshot()));
                text(c, regular, 10, 48, 665, "Period: " + p.getPayrollRun().getYear() + "-" + String.format("%02d", p.getPayrollRun().getMonth()));
                text(c, regular, 9, 48, 648, "Working: " + p.getWorkingDays() + "   Present: " + p.getPresentDays() + "   Paid leave: " + p.getPaidLeaveDays() + "   Unpaid leave: " + p.getUnpaidLeaveDays() + "   Payable: " + p.getPayableDays());
                int y = 620;
                text(c, bold, 10, 48, y, "EARNINGS AND DEDUCTIONS");
                y -= 22;
                for (PayrollLineItem line : p.getLines()) {
                    text(c, regular, 9, 48, y, safe(line.getCategory() + "  " + line.getComponentName()));
                    text(c, regular, 9, 450, y, "INR " + line.getAmount().toPlainString());
                    y -= 16;
                    if (y < 120) break;
                }
                y -= 8;
                text(c, bold, 10, 48, y, "Gross earnings: INR " + p.getGross().toPlainString());
                y -= 18;
                text(c, bold, 10, 48, y, "Total employee deductions: INR " + p.getDeductions().toPlainString());
                y -= 18;
                text(c, bold, 12, 48, y, "NET SALARY: INR " + p.getNet().toPlainString());
                y -= 20;
                text(c, regular, 9, 48, y, "Net salary in words: Indian Rupees " + amountInWords(p.getNet()));
                y -= 18;
                text(c, regular, 9, 48, y, "Payment status: " + paymentStatus + "   Payment date: " + paymentDate);
                text(c, regular, 8, 48, 60, "Computer generated payslip. Employer contributions are excluded from employee deductions.");
            }
            document.save(output);
            return output.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Could not render payslip PDF.", e);
        }
    }

    private static void text(PDPageContentStream c, PDType1Font font, int size, int x, int y, String value) throws IOException {
        c.beginText();
        c.setFont(font, size);
        c.newLineAtOffset(x, y);
        c.showText(safe(value));
        c.endText();
    }

    private static String safe(String s) {
        return s == null ? "" : s.replaceAll("[^\\x20-\\x7E]", "?");
    }

    private static String amountInWords(java.math.BigDecimal amount) {
        long rupees = amount.longValue();
        int paise = amount.remainder(java.math.BigDecimal.ONE).movePointRight(2).abs().intValue();
        String value = indianWords(rupees) + " Rupees";
        return paise == 0 ? value + " only" : value + " and " + indianWords(paise) + " Paise only";
    }

    private static String indianWords(long number) {
        if (number == 0) return "Zero";
        String[] ones = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};
        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};
        if (number < 0) return "Minus " + indianWords(-number);
        if (number < 20) return ones[(int) number];
        if (number < 100) return tens[(int) number / 10] + (number % 10 == 0 ? "" : " " + ones[(int) number % 10]);
        if (number < 1000)
            return ones[(int) number / 100] + " Hundred" + (number % 100 == 0 ? "" : " " + indianWords(number % 100));
        String[] labels = {"Thousand", "Lakh", "Crore", "Arab", "Kharab"};
        long divisor = 1000;
        int index = 0;
        while (index < labels.length) {
            long group = number / divisor;
            if (group > 0)
                return indianWords(group) + " " + labels[index] + (number % divisor == 0 ? "" : " " + indianWords(number % divisor));
            divisor *= index == 0 ? 100 : 100;
            index++;
        }
        return Long.toString(number);
    }
}
