package com.pesu.expensesubsystem.dto;

import com.pesu.expensesubsystem.enums.ClaimStatus;

public class ApprovalRequestDTO {
    private Long claimId;
    private String approverId;
    private ClaimStatus status;
    private String comments;
    
    public ApprovalRequestDTO(Long claimId, String approverId, ClaimStatus status, String comments) {
        this.claimId = claimId;
        this.approverId = approverId;
        this.status = status;
        this.comments = comments;
    }
    
    public Long getClaimId() { return claimId; }
    public String getApproverId() { return approverId; }
    public ClaimStatus getStatus() { return status; }
    public String getComments() { return comments; }
}