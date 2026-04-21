package com.pesu.expensesubsystem.patterns.structural;

import java.util.Random;

/**
 * Adaptee - External Payroll system with different interface
 */
public class ExternalPayrollAPI {
    private static final Random random = new Random();
    
    public String processReimbursement(String employeeCode, String claimReference, 
                                      String amount, String metadata) {
        System.out.println("[ExternalPayrollAPI] Processing: " + employeeCode);
        
        if (random.nextInt(5) == 0) {
            throw new RuntimeException("Payroll service temporarily unavailable");
        }
        
        return "SUCCESS:" + claimReference;
    }
    
    public boolean checkHealth() {
        return random.nextInt(10) > 2;
    }
}