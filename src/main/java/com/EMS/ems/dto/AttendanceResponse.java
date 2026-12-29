
package com.EMS.ems.dto;

import com.EMS.ems.entity.AttendanceRecord;
import com.EMS.ems.entity.AttendanceStatus;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendanceResponse(
        Long id,
        Long employeeId,
        String username,
        String employeeName,
        LocalDate attendanceDate,
        AttendanceStatus status,
        String remarks,
        String markedBy,
        LocalDateTime markedAt
) {
    public static AttendanceResponse from(AttendanceRecord record) {
        String employeeName =
                record.getEmployee().getFirstName() + " " +
                        record.getEmployee().getLastName();

        return new AttendanceResponse(
                record.getId(),
                record.getEmployee().getId(),
                record.getEmployee().getUsername(),
                employeeName.trim(),
                record.getAttendanceDate(),
                record.getStatus(),
                record.getRemarks(),
                record.getMarkedBy() == null
                        ? null
                        : record.getMarkedBy().getUsername(),
                record.getMarkedAt()
        );
    }
}
