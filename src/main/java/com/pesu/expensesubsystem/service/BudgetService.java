package com.pesu.expensesubsystem.service;

import com.pesu.expensesubsystem.entity.DepartmentBudget;
import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.exception.BudgetExceededException;
import com.pesu.expensesubsystem.repository.BudgetRepository;
import com.pesu.expensesubsystem.repository.EmployeeRepository;
import com.pesu.expensesubsystem.utils.LoggerUtil;

public class BudgetService {
    private final BudgetRepository budgetRepository;
    private final EmployeeRepository employeeRepository;
    
    public BudgetService(BudgetRepository budgetRepository, EmployeeRepository employeeRepository) {
        this.budgetRepository = budgetRepository;
        this.employeeRepository = employeeRepository;
    }
    
    public void checkBudget(ExpenseClaim claim) {
        Employee employee = employeeRepository.getEmployeeOrThrow(claim.getEmployeeId());
        DepartmentBudget budget = budgetRepository.findByDepartment(employee.getDepartment())
                .orElseThrow(() -> new RuntimeException("No budget found for department: " + employee.getDepartment()));
        
        LoggerUtil.logInfo("Checking budget for " + employee.getDepartment() + 
                          ". Available: " + budget.getRemainingBudget() + 
                          ", Requested: " + claim.getAmount());
        
        if (budget.wouldExceedBudget(claim.getAmount())) {
            throw new BudgetExceededException(employee.getDepartment(), budget.getRemainingBudget());
        }
    }
    
    public void updateBudgetOnApproval(ExpenseClaim claim) {
        Employee employee = employeeRepository.getEmployeeOrThrow(claim.getEmployeeId());
        DepartmentBudget budget = budgetRepository.findByDepartment(employee.getDepartment())
                .orElseThrow(() -> new RuntimeException("No budget found for department: " + employee.getDepartment()));
        
        budget.addExpense(claim.getAmount());
        budgetRepository.save(budget);
        
        LoggerUtil.logInfo("Budget updated for " + employee.getDepartment() + 
                          ". New spent: " + budget.getCurrentSpent());
    }
}