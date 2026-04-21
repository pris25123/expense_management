package com.pesu.expensesubsystem.entity;

import com.pesu.expensesubsystem.enums.ClaimStatus;
import com.pesu.expensesubsystem.enums.CategoryType;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ExpenseClaim {
    private Long claimId;
    private String employeeId;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private ClaimStatus status;
    private String description;
    private CategoryType category;
    private LocalDate submissionDate;
    private String approvedBy;
    private List<Receipt> receipts;
    
    public ExpenseClaim() {
        this.status = ClaimStatus.PENDING;
        this.submissionDate = LocalDate.now();
        this.receipts = new ArrayList<>();
    }
    
    public ExpenseClaim(String employeeId, BigDecimal amount, LocalDate expenseDate, 
                       String description, CategoryType category) {
        this();
        this.employeeId = employeeId;
        setAmount(amount);
        this.expenseDate = expenseDate;
        this.description = description;
        this.category = category;
    }
    
    public Long getClaimId() { return claimId; }
    public void setClaimId(Long claimId) { this.claimId = claimId; }
    
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    
    public BigDecimal getAmount() { return amount; }
    
    public void setAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Claim amount must be greater than 0");
        }
        this.amount = amount;
    }
    
    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }
    
    public ClaimStatus getStatus() { return status; }
    
    public void setStatus(ClaimStatus status) {
        if (this.status == ClaimStatus.APPROVED && status == ClaimStatus.REJECTED) {
            throw new IllegalStateException("Cannot reject an already approved claim");
        }
        if (this.status == ClaimStatus.REJECTED && status == ClaimStatus.APPROVED) {
            throw new IllegalStateException("Cannot approve a rejected claim");
        }
        this.status = status;
    }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public CategoryType getCategory() { return category; }
    public void setCategory(CategoryType category) { this.category = category; }
    
    public LocalDate getSubmissionDate() { return submissionDate; }
    public void setSubmissionDate(LocalDate submissionDate) { this.submissionDate = submissionDate; }
    
    public String getApprovedBy() { return approvedBy; }
    public void setApprovedBy(String approvedBy) { this.approvedBy = approvedBy; }
    
    public List<Receipt> getReceipts() { return receipts; }
    public void addReceipt(Receipt receipt) { this.receipts.add(receipt); }
    
    @Override
    public String toString() {
        return String.format("ExpenseClaim{id=%d, employee=%s, amount=%s, status=%s}", 
                           claimId, employeeId, amount, status);
    }
}