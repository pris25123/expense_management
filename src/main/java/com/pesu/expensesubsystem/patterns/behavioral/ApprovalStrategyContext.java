package com.pesu.expensesubsystem.patterns.behavioral;

import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;

public class ApprovalStrategyContext {
    private ApprovalStrategy strategy;
    
    public void setStrategy(ApprovalStrategy strategy) { this.strategy = strategy; }
    
    public boolean approve(ExpenseClaim claim, Employee approver) {
        return strategy.canApprove(claim, approver);
    }
    
    public String getStrategyName() { return strategy.getStrategyName(); }
}