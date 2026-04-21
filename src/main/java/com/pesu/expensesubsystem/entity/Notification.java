package com.pesu.expensesubsystem.entity;

import java.time.LocalDateTime;

public class Notification {
    private Long notificationId;
    private String recipientId;
    private String message;
    private String status;
    private LocalDateTime sentDate;
    
    public Notification(String recipientId, String message) {
        this.recipientId = recipientId;
        this.message = message;
        this.status = "PENDING";
    }
    
    public Long getNotificationId() { return notificationId; }
    public void setNotificationId(Long notificationId) { this.notificationId = notificationId; }
    public String getRecipientId() { return recipientId; }
    public String getMessage() { return message; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getSentDate() { return sentDate; }
    public void setSentDate(LocalDateTime sentDate) { this.sentDate = sentDate; }
}