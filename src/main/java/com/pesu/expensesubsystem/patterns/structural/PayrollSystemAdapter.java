package com.pesu.expensesubsystem.patterns.structural;

import com.pesu.expensesubsystem.dto.PayrollDataDTO;
import com.pesu.expensesubsystem.exception.PayrollServiceUnavailableException;
import com.pesu.expensesubsystem.utils.LoggerUtil;

public class PayrollSystemAdapter implements PayrollSystem {
    private final ExternalPayrollAPI externalPayrollAPI;
    private static final int MAX_RETRIES = 3;
    
    public PayrollSystemAdapter(ExternalPayrollAPI externalPayrollAPI) {
        this.externalPayrollAPI = externalPayrollAPI;
    }
    
    @Override
    public void sendReimbursement(PayrollDataDTO payrollData) {
        LoggerUtil.logInfo("Sending to Payroll: Employee " + payrollData.getEmployeeId());
        
        Exception lastException = null;
        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                String result = externalPayrollAPI.processReimbursement(
                    payrollData.getEmployeeId(),
                    payrollData.getClaimId().toString(),
                    payrollData.getApprovedAmount().toString(),
                    "{\"payPeriod\":\"" + payrollData.getPayPeriod() + "\"}"
                );
                LoggerUtil.logInfo("Payroll successful: " + result);
                return;
            } catch (Exception e) {
                lastException = e;
                LoggerUtil.logWarning("Payroll attempt " + attempt + " failed");
                if (attempt < MAX_RETRIES) {
                    try { Thread.sleep(2000 * attempt); } 
                    catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
                }
            }
        }
        throw new PayrollServiceUnavailableException(lastException);
    }
    
    @Override
    public boolean isAvailable() {
        return externalPayrollAPI.checkHealth();
    }
}