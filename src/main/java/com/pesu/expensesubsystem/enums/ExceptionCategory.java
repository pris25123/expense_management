package com.pesu.expensesubsystem.enums;

public enum ExceptionCategory {
    MAJOR("Critical error requiring immediate attention"),
    MINOR("Non-critical error that can be handled gracefully"),
    WARNING("Warning that doesn't stop execution but needs logging");
    
    private final String description;
    
    ExceptionCategory(String description) {
        this.description = description;
    }
    
    public String getDescription() { return description; }
}