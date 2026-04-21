package com.pesu.expensesubsystem.exception;

import com.pesu.expensesubsystem.enums.ExceptionCategory;

public class PayrollServiceUnavailableException extends ExpenseSubsystemException {
    public PayrollServiceUnavailableException() {
        super("Unable to connect to Payroll system",
              "PAYROLL_SERVICE_UNAVAILABLE",
              ExceptionCategory.MAJOR);
    }
    
    public PayrollServiceUnavailableException(Throwable cause) {
        super("Unable to connect to Payroll system",
              "PAYROLL_SERVICE_UNAVAILABLE",
              ExceptionCategory.MAJOR,
              cause);
    }
}