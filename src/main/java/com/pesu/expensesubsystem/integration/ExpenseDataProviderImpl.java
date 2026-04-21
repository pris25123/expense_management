package com.pesu.expensesubsystem.integration;

import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import com.pesu.expensesubsystem.repository.ClaimRepository;
import com.pesu.expensesubsystem.mock.MockClaimRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ExpenseDataProviderImpl implements ExpenseDataProvider {
    
    private final ClaimRepository claimRepository;
    
    public ExpenseDataProviderImpl() {
        this.claimRepository = new MockClaimRepository();
    }
    
    public ExpenseDataProviderImpl(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }
    
    @Override
    public List<ApprovedClaimDTO> getApprovedClaimsForPayroll() {
        List<ExpenseClaim> approvedClaims = claimRepository.findByStatus(ClaimStatus.APPROVED);
        List<ApprovedClaimDTO> result = new ArrayList<>();
        
        for (ExpenseClaim claim : approvedClaims) {
            ApprovedClaimDTO dto = new ApprovedClaimDTO();
            dto.setClaimId(String.valueOf(claim.getClaimId()));
            dto.setEmployeeId(claim.getEmployeeId());
            dto.setAmount(claim.getAmount());
            dto.setApprovalDate(claim.getSubmissionDate().toString());
            result.add(dto);
        }
        return result;
    }
}