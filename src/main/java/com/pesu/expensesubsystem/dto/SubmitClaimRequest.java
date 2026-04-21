package com.pesu.expensesubsystem.dto;

import com.pesu.expensesubsystem.enums.CategoryType;
import java.math.BigDecimal;
import java.time.LocalDate;

public class SubmitClaimRequest {
    private String employeeId;
    private BigDecimal amount;
    private LocalDate expenseDate;
    private String description;
    private CategoryType category;
    
    public SubmitClaimRequest() {}
    
    public SubmitClaimRequest(String employeeId, BigDecimal amount, LocalDate expenseDate, 
                             String description, CategoryType category) {
        this.employeeId = employeeId;
        this.amount = amount;
        this.expenseDate = expenseDate;
        this.description = description;
        this.category = category;
    }
    
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public CategoryType getCategory() { return category; }
    public void setCategory(CategoryType category) { this.category = category; }
}