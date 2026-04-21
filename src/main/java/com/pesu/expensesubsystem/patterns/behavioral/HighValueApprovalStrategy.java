package com.pesu.expensesubsystem.patterns.behavioral;

import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ClaimStatus;

public class HighValueApprovalStrategy implements ApprovalStrategy {
    @Override
    public boolean canApprove(ExpenseClaim claim, Employee approver) {
        return approver.isManager() && claim.getAmount().doubleValue() >= 10000;
    }
    
    @Override
    public ClaimStatus getDefaultStatus() { return ClaimStatus.PENDING; }
    
    @Override
    public String getStrategyName() { return "HIGH_VALUE_APPROVAL"; }
}