package com.pesu.expensesubsystem.entity;

import java.time.LocalDateTime;

public class Receipt {
    private Long receiptId;
    private Long claimId;
    private String filePath;
    private String fileName;
    private LocalDateTime uploadDate;
    
    public Receipt(Long claimId, String filePath, String fileName) {
        this.claimId = claimId;
        this.filePath = filePath;
        this.fileName = fileName;
        this.uploadDate = LocalDateTime.now();
    }
    
    public Long getReceiptId() { return receiptId; }
    public void setReceiptId(Long receiptId) { this.receiptId = receiptId; }
    public Long getClaimId() { return claimId; }
    public String getFilePath() { return filePath; }
    public String getFileName() { return fileName; }
    public LocalDateTime getUploadDate() { return uploadDate; }
}