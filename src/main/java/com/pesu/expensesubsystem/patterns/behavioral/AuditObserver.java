package com.pesu.expensesubsystem.patterns.behavioral;

import com.pesu.expensesubsystem.entity.AuditLog;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ActionType;
import com.pesu.expensesubsystem.repository.AuditRepository;
import com.pesu.expensesubsystem.utils.LoggerUtil;

public class AuditObserver implements ClaimObserver {
    private final AuditRepository auditRepository;
    
    public AuditObserver(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }
    
    @Override
    public void onClaimStatusChanged(ExpenseClaim claim) {
        ActionType action;
        if (claim.getStatus().isApproved()) {
            action = ActionType.CLAIM_APPROVED;
        } else if (claim.getStatus().isRejected()) {
            action = ActionType.CLAIM_REJECTED;
        } else {
            action = ActionType.CLAIM_MODIFIED;
        }
        AuditLog log = new AuditLog(claim.getEmployeeId(), action,
                                   "Claim status changed to: " + claim.getStatus());
        log.setClaimId(claim.getClaimId());
        auditRepository.save(log);
    }
    
    @Override
    public void onClaimSubmitted(ExpenseClaim claim) {
        AuditLog log = new AuditLog(claim.getEmployeeId(), ActionType.CLAIM_SUBMITTED,
                                   "Claim submitted: Amount=" + claim.getAmount());
        log.setClaimId(claim.getClaimId());
        auditRepository.save(log);
    }
}