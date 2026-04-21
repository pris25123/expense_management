package com.pesu.expensesubsystem.exception;

import com.pesu.expensesubsystem.enums.ExceptionCategory;

public abstract class ExpenseSubsystemException extends RuntimeException {
    private final String errorCode;
    private final ExceptionCategory category;
    
    public ExpenseSubsystemException(String message, String errorCode, ExceptionCategory category) {
        super(message);
        this.errorCode = errorCode;
        this.category = category;
    }
    
    public ExpenseSubsystemException(String message, String errorCode, ExceptionCategory category, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
        this.category = category;
    }
    
    public String getErrorCode() { return errorCode; }
    public ExceptionCategory getCategory() { return category; }
}