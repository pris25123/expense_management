package com.pesu.expensesubsystem.dto;

import java.math.BigDecimal;

public class PayrollDataDTO {
    private String employeeId;
    private Long claimId;
    private BigDecimal approvedAmount;
    private BigDecimal totalAmount;
    private String payPeriod;
    
    public PayrollDataDTO(String employeeId, Long claimId, BigDecimal approvedAmount) {
        this.employeeId = employeeId;
        this.claimId = claimId;
        this.approvedAmount = approvedAmount;
        this.totalAmount = approvedAmount;
    }
    
    public String getEmployeeId() { return employeeId; }
    public Long getClaimId() { return claimId; }
    public BigDecimal getApprovedAmount() { return approvedAmount; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public String getPayPeriod() { return payPeriod; }
    public void setPayPeriod(String payPeriod) { this.payPeriod = payPeriod; }
}