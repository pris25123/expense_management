package com.pesu.expensesubsystem.exception;

import com.pesu.expensesubsystem.enums.ExceptionCategory;

public class UnauthorizedApprovalException extends ExpenseSubsystemException {
    public UnauthorizedApprovalException(String userId, String role, Long claimId) {
        super("User does not have permission to approve claims. User: " + userId + 
              ", Role: " + role + ", Claim: " + claimId,
              "UNAUTHORIZED_APPROVAL",
              ExceptionCategory.MAJOR);
    }
}