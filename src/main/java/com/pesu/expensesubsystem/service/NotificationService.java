package com.pesu.expensesubsystem.service;

import com.pesu.expensesubsystem.utils.LoggerUtil;

public class NotificationService {
    
    public void sendNotification(String recipientId, String message) {
        LoggerUtil.logInfo("Sending notification to " + recipientId + ": " + message);
        // In real system, would call email/SMS API
    }
    
    public void notifyFinance(String department, String message) {
        sendNotification("FINANCE_TEAM", "[FINANCE] Department " + department + ": " + message);
    }
    
    public void notifySecurity(String message) {
        sendNotification("SECURITY_TEAM", "[SECURITY] " + message);
    }
    
    public void notifyHR(String message) {
        sendNotification("HR_TEAM", "[HR] " + message);
    }
}