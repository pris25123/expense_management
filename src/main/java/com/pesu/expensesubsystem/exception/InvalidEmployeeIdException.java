package com.pesu.expensesubsystem.exception;

import com.pesu.expensesubsystem.enums.ExceptionCategory;

public class InvalidEmployeeIdException extends ExpenseSubsystemException {
    public InvalidEmployeeIdException(String employeeId) {
        super("Employee ID not found in the system: " + employeeId,
              "INVALID_EMPLOYEE_ID",
              ExceptionCategory.MAJOR);
    }
}