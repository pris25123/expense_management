package com.pesu.expensesubsystem;

import com.pesu.expensesubsystem.dto.*;
import com.pesu.expensesubsystem.enums.CategoryType;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import com.pesu.expensesubsystem.facade.ExpenseSubsystemFacade;
import com.pesu.expensesubsystem.utils.LoggerUtil;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * This is just a DEMO class to show how the subsystem would be used.
 * 
 * In the actual project, the MAIN PROJECT would create repository implementations
 * (connected to central DB) and pass them to the facade.
 */
public class ExpenseSubsystemMain {
    
    public static void main(String[] args) {
        LoggerUtil.logInfo("=== Expense Management Subsystem Demo ===");
        LoggerUtil.logInfo("NOTE: This is just a demonstration. In production,");
        LoggerUtil.logInfo("the main project will provide repository implementations.");
        
        // In a real scenario, the main project would do:
        // ClaimRepository claimRepo = new CentralDBClaimRepository();
        // EmployeeRepository empRepo = new CentralDBEmployeeRepository();
        // ... etc.
        // ExpenseSubsystemFacade facade = new ExpenseSubsystemFacade(claimRepo, empRepo, ...);
        
        LoggerUtil.logInfo("\nSubsystem is ready for integration.");
        LoggerUtil.logInfo("Refer to README.md for integration instructions.");
    }
}