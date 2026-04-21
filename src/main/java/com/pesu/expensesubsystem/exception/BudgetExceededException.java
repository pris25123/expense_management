package com.pesu.expensesubsystem.exception;

import com.pesu.expensesubsystem.enums.ExceptionCategory;
import java.math.BigDecimal;

public class BudgetExceededException extends ExpenseSubsystemException {
    private final BigDecimal remainingBudget;
    
    public BudgetExceededException(String department, BigDecimal remainingBudget) {
        super("Claim amount exceeds available department budget for this month. " +
              "Remaining budget: " + remainingBudget,
              "BUDGET_EXCEEDED",
              ExceptionCategory.MAJOR);
        this.remainingBudget = remainingBudget;
    }
    
    public BigDecimal getRemainingBudget() { return remainingBudget; }
}