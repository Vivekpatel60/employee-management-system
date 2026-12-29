package com.EMS.ems.service;

import com.EMS.ems.dto.LeaveApplicationRequest;
import com.EMS.ems.dto.LeaveApplicationResponse;
import com.EMS.ems.dto.LeaveBalanceResponse;
import com.EMS.ems.dto.LeaveReviewRequest;
import com.EMS.ems.entity.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/** Compatibility facade that delegates leave use cases to focused services. */
@Service
public class LeaveManagementService {
    private final LeaveApplicationService applications;
    private final LeaveQueryService queries;
    private final LeaveReviewService reviews;
    private final LeaveCancellationService cancellations;

    public LeaveManagementService(
            LeaveApplicationService applications,
            LeaveQueryService queries,
            LeaveReviewService reviews,
            LeaveCancellationService cancellations) {
        this.applications = applications;
        this.queries = queries;
        this.reviews = reviews;
        this.cancellations = cancellations;
    }

    public LeaveApplicationResponse applyLeave(String username, LeaveApplicationRequest request) {
        return applications.applyLeave(username, request);
    }

    public Page<LeaveApplicationResponse> getMyLeaves(String username, Pageable pageable) {
        return queries.getMyLeaves(username, pageable);
    }

    public LeaveBalanceResponse getMyBalance(String username, int year) {
        return queries.getMyBalance(username, year);
    }

    public Page<LeaveApplicationResponse> getApplications(LeaveStatus status, Pageable pageable) {
        return queries.getApplications(status, pageable);
    }

    public LeaveApplicationResponse approveLeave(Long leaveId, String adminUsername, LeaveReviewRequest request) {
        return reviews.approveLeave(leaveId, adminUsername, request);
    }

    public LeaveApplicationResponse rejectLeave(Long leaveId, String adminUsername, LeaveReviewRequest request) {
        return reviews.rejectLeave(leaveId, adminUsername, request);
    }

    public LeaveApplicationResponse cancelLeave(Long leaveId, String username) {
        return cancellations.cancelLeave(leaveId, username);
    }
}
