package com.EMS.ems.dto;

import com.EMS.ems.entity.LeaveApplication;
import com.EMS.ems.entity.LeaveStatus;

import java.time.Instant;
import java.time.LocalDate;

public record LeaveApplicationResponse(
        Long id,
        Long employeeId,
        String employeeName,
        LocalDate startDate,
        LocalDate endDate,
        String reason,
        LeaveStatus status,
        Integer requestedDays,
        Integer advanceNoticeDays,
        Boolean paidLeaveEligible,
        Integer paidLeaveDays,
        Integer unpaidLeaveDays,
        String adminRemark,
        String reviewedBy,
        Instant appliedAt,
        Instant reviewedAt
) {
    public static LeaveApplicationResponse from(LeaveApplication leave) {
        String employeeName =
                leave.getEmployee().getFirstName() + " "
                        + leave.getEmployee().getLastName();

        return new LeaveApplicationResponse(
                leave.getId(),
                leave.getEmployee().getId(),
                employeeName.trim(),
                leave.getStartDate(),
                leave.getEndDate(),
                leave.getReason(),
                leave.getStatus(),
                leave.getRequestedDays(),
                leave.getAdvanceNoticeDays(),
                leave.getPaidLeaveEligible(),
                leave.getPaidLeaveDays(),
                leave.getUnpaidLeaveDays(),
                leave.getAdminRemark(),
                leave.getReviewedBy() == null
                        ? null
                        : leave.getReviewedBy().getUsername(),
                leave.getAppliedAt(),
                leave.getReviewedAt()
        );
    }
}