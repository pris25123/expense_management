package com.pesu.expensesubsystem.patterns.structural;

import com.pesu.expensesubsystem.dto.PayrollDataDTO;

public interface PayrollSystem {
    void sendReimbursement(PayrollDataDTO payrollData);
    boolean isAvailable();
}