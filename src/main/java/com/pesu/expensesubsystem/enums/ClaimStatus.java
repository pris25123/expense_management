package com.pesu.expensesubsystem.enums;

public enum ClaimStatus {
    PENDING("Pending", "Claim submitted, waiting for approval"),
    APPROVED("Approved", "Claim has been approved"),
    REJECTED("Rejected", "Claim has been rejected"),
    TIMEOUT_REASSIGNED("Timeout Reassigned", "Claim reassigned due to approval timeout");
    
    private final String displayName;
    private final String description;
    
    ClaimStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public boolean isApproved() { return this == APPROVED; }
    public boolean isPending() { return this == PENDING; }
    public boolean isRejected() { return this == REJECTED; }
}