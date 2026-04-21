package com.pesu.expensesubsystem.entity;

import java.math.BigDecimal;

/**
 * DepartmentBudget entity - Data from Central DB
 */
public class DepartmentBudget {
    private Integer departmentId;
    private String departmentName;
    private BigDecimal budgetLimit;
    private BigDecimal currentSpent;
    
    public DepartmentBudget(Integer departmentId, String departmentName, 
                           BigDecimal budgetLimit, BigDecimal currentSpent) {
        this.departmentId = departmentId;
        this.departmentName = departmentName;
        this.budgetLimit = budgetLimit;
        this.currentSpent = currentSpent != null ? currentSpent : BigDecimal.ZERO;
    }
    
    public Integer getDepartmentId() { return departmentId; }
    public String getDepartmentName() { return departmentName; }
    public BigDecimal getBudgetLimit() { return budgetLimit; }
    public BigDecimal getCurrentSpent() { return currentSpent; }
    
    public boolean wouldExceedBudget(BigDecimal additionalAmount) {
        if (additionalAmount == null) return false;
        BigDecimal newTotal = currentSpent.add(additionalAmount);
        return newTotal.compareTo(budgetLimit) > 0;
    }
    
    public void addExpense(BigDecimal amount) {
        if (wouldExceedBudget(amount)) {
            throw new IllegalArgumentException("Adding this expense would exceed budget limit");
        }
        this.currentSpent = this.currentSpent.add(amount);
    }
    
    public BigDecimal getRemainingBudget() {
        return budgetLimit.subtract(currentSpent);
    }
}