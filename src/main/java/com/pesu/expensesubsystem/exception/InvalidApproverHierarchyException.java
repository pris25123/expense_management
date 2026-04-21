package com.pesu.expensesubsystem.exception;

import com.pesu.expensesubsystem.enums.ExceptionCategory;

public class InvalidApproverHierarchyException extends ExpenseSubsystemException {
    public InvalidApproverHierarchyException(String managerId, String employeeId) {
        super("Doesn't match reporting hierarchy.",
                "INVALID_APPROVER_HIERARCHY",
                ExceptionCategory.MAJOR);
    }
}