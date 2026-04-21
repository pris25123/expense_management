package com.pesu.expensesubsystem.dto;

import com.pesu.expensesubsystem.enums.ClaimStatus;

public class SubmitClaimResponse {
    private Long claimId;
    private ClaimStatus status;
    private String message;
    private boolean success;
    
    public SubmitClaimResponse(boolean success, String message) {
        this.success = success;
        this.message = message;
    }
    
    public SubmitClaimResponse(Long claimId, ClaimStatus status, String message, boolean success) {
        this.claimId = claimId;
        this.status = status;
        this.message = message;
        this.success = success;
    }
    
    public Long getClaimId() { return claimId; }
    public ClaimStatus getStatus() { return status; }
    public String getMessage() { return message; }
    public boolean isSuccess() { return success; }
}