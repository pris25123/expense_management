package com.pesu.expensesubsystem.patterns.behavioral;

import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ClaimStatus;

public interface ApprovalStrategy {
    boolean canApprove(ExpenseClaim claim, Employee approver);
    ClaimStatus getDefaultStatus();
    String getStrategyName();
}