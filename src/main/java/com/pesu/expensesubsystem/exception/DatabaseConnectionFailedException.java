package com.pesu.expensesubsystem.exception;

import com.pesu.expensesubsystem.enums.ExceptionCategory;

public class DatabaseConnectionFailedException extends ExpenseSubsystemException {
    public DatabaseConnectionFailedException() {
        super("Unable to connect to central database",
              "DATABASE_CONNECTION_FAILED",
              ExceptionCategory.MAJOR);
    }
}