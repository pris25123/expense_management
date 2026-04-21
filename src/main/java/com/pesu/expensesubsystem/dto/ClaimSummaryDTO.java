package com.pesu.expensesubsystem.dto;

import com.pesu.expensesubsystem.enums.CategoryType;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import java.math.BigDecimal;
import java.time.LocalDate;

public class ClaimSummaryDTO {
    private Long claimId;
    private String employeeId;
    private BigDecimal amount;
    private ClaimStatus status;
    private CategoryType category;
    private LocalDate submissionDate;
    
    public ClaimSummaryDTO(Long claimId, String employeeId, BigDecimal amount,
                          ClaimStatus status, CategoryType category, LocalDate submissionDate) {
        this.claimId = claimId;
        this.employeeId = employeeId;
        this.amount = amount;
        this.status = status;
        this.category = category;
        this.submissionDate = submissionDate;
    }
    
    public Long getClaimId() { return claimId; }
    public String getEmployeeId() { return employeeId; }
    public BigDecimal getAmount() { return amount; }
    public ClaimStatus getStatus() { return status; }
    public CategoryType getCategory() { return category; }
    public LocalDate getSubmissionDate() { return submissionDate; }
}