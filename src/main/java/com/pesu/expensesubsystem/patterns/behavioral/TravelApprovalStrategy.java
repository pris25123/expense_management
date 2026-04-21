package com.pesu.expensesubsystem.patterns.behavioral;

import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ClaimStatus;

public class TravelApprovalStrategy implements ApprovalStrategy {
    @Override
    public boolean canApprove(ExpenseClaim claim, Employee approver) {
        return approver.isManager() || approver.isHR();
    }
    
    @Override
    public ClaimStatus getDefaultStatus() { return ClaimStatus.PENDING; }
    
    @Override
    public String getStrategyName() { return "TRAVEL_APPROVAL"; }
}