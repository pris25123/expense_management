package com.pesu.expensesubsystem.entity;

import com.pesu.expensesubsystem.enums.ClaimStatus;
import java.time.LocalDateTime;

public class ClaimApproval {
    private Long approvalId;
    private Long claimId;
    private String approverId;
    private ClaimStatus status;
    private String comments;
    private LocalDateTime approvalDate;
    
    public ClaimApproval(Long claimId, String approverId, ClaimStatus status, String comments) {
        this.claimId = claimId;
        this.approverId = approverId;
        this.status = status;
        this.comments = comments;
        this.approvalDate = LocalDateTime.now();
    }
    
    public Long getApprovalId() { return approvalId; }
    public void setApprovalId(Long approvalId) { this.approvalId = approvalId; }
    public Long getClaimId() { return claimId; }
    public String getApproverId() { return approverId; }
    public ClaimStatus getStatus() { return status; }
    public String getComments() { return comments; }
    public LocalDateTime getApprovalDate() { return approvalDate; }
}