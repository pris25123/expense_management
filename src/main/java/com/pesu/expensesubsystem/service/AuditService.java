package com.pesu.expensesubsystem.service;

import com.pesu.expensesubsystem.entity.AuditLog;
import com.pesu.expensesubsystem.enums.ActionType;
import com.pesu.expensesubsystem.exception.ExpenseSubsystemException;
import com.pesu.expensesubsystem.repository.AuditRepository;
import com.pesu.expensesubsystem.utils.LoggerUtil;

public class AuditService {
    private final AuditRepository auditRepository;
    
    public AuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }
    
    public void logAction(String employeeId, ActionType action, String details) {
        AuditLog log = new AuditLog(employeeId, action, details);
        auditRepository.save(log);
        LoggerUtil.logDebug("Audit log: " + action + " - " + details);
    }
    
    public void logException(String employeeId, ExpenseSubsystemException exception) {
        AuditLog log = new AuditLog(employeeId, ActionType.EXCEPTION_OCCURRED, 
                                   exception.getMessage(), exception.getErrorCode());
        auditRepository.save(log);
        LoggerUtil.logError("Exception logged: " + exception.getErrorCode());
    }
    
    public void logSecurityAlert(String userId, String details) {
        AuditLog log = new AuditLog(userId, ActionType.UNAUTHORIZED_ACCESS, details);
        auditRepository.save(log);
        LoggerUtil.logWarning("SECURITY ALERT: " + details);
    }
}