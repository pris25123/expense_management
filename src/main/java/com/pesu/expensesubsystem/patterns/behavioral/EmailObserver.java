package com.pesu.expensesubsystem.patterns.behavioral;

import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.repository.EmployeeRepository;
import com.pesu.expensesubsystem.utils.LoggerUtil;

public class EmailObserver implements ClaimObserver {
    private final EmployeeRepository employeeRepository;
    
    public EmailObserver(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }
    
    @Override
    public void onClaimStatusChanged(ExpenseClaim claim) {
        employeeRepository.findById(claim.getEmployeeId()).ifPresent(emp -> {
            String emailBody = String.format(
                "Your claim #%d has been %s. Amount: %s",
                claim.getClaimId(), claim.getStatus(), claim.getAmount()
            );
            sendEmail(emp.getEmail(), "Claim Status Update", emailBody);
        });
    }
    
    @Override
    public void onClaimSubmitted(ExpenseClaim claim) {
        employeeRepository.findById(claim.getEmployeeId()).ifPresent(emp -> {
            String emailBody = String.format(
                "Your claim #%d has been submitted. Amount: %s",
                claim.getClaimId(), claim.getAmount()
            );
            sendEmail(emp.getEmail(), "Claim Submitted", emailBody);
        });
    }
    
    private void sendEmail(String to, String subject, String body) {
        LoggerUtil.logInfo("EMAIL to: " + to + " | Subject: " + subject);
    }
}