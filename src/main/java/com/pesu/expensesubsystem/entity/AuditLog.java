package com.pesu.expensesubsystem.entity;

import com.pesu.expensesubsystem.enums.ActionType;
import java.time.LocalDateTime;

public class AuditLog {
    private Long logId;
    private Long claimId;
    private String employeeId;
    private ActionType action;
    private String details;
    private LocalDateTime timestamp;
    private String exceptionName;
    
    public AuditLog(String employeeId, ActionType action, String details) {
        this.employeeId = employeeId;
        this.action = action;
        this.details = details;
        this.timestamp = LocalDateTime.now();
    }
    
    public AuditLog(String employeeId, ActionType action, String details, String exceptionName) {
        this(employeeId, action, details);
        this.exceptionName = exceptionName;
    }
    
    public Long getLogId() { return logId; }
    public void setLogId(Long logId) { this.logId = logId; }
    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }
    public String getEmployeeId() { return employeeId; }
    public ActionType getAction() { return action; }
    public String getDetails() { return details; }
    public LocalDateTime getTimestamp() { return timestamp; }
    public String getExceptionName() { return exceptionName; }
}