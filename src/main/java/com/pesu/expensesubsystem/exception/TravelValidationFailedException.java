package com.pesu.expensesubsystem.exception;

import com.pesu.expensesubsystem.enums.ExceptionCategory;

public class TravelValidationFailedException extends ExpenseSubsystemException {
    public TravelValidationFailedException(String employeeId, String claimDate) {
        super("Expense claimed for travel but employee was not on official travel. " +
              "Employee: " + employeeId + ", Date: " + claimDate,
              "TRAVEL_VALIDATION_FAILED",
              ExceptionCategory.MAJOR);
    }
}