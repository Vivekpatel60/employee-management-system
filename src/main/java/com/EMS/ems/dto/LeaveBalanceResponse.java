package com.EMS.ems.dto;

import com.EMS.ems.entity.EmployeeLeaveBalance;

public record LeaveBalanceResponse(
        Integer leaveYear,
        Integer allocatedDays,
        Integer usedDays,
        Integer remainingDays
) {
    public static LeaveBalanceResponse from(EmployeeLeaveBalance balance) {
        return new LeaveBalanceResponse(
                balance.getLeaveYear(),
                balance.getAllocatedDays(),
                balance.getUsedDays(),
                balance.getRemainingDays()
        );
    }
}