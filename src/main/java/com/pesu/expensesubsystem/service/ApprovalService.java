package com.pesu.expensesubsystem.service;

import com.pesu.expensesubsystem.dto.ApprovalRequestDTO;
import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import com.pesu.expensesubsystem.exception.UnauthorizedApprovalException;
import com.pesu.expensesubsystem.patterns.behavioral.*;
import com.pesu.expensesubsystem.repository.ClaimRepository;
import com.pesu.expensesubsystem.repository.EmployeeRepository;
import com.pesu.expensesubsystem.utils.LoggerUtil;

public class ApprovalService {
    private final ClaimRepository claimRepository;
    private final EmployeeRepository employeeRepository;
    private final ValidationService validationService;
    private final BudgetService budgetService;
    private final ClaimNotifier claimNotifier;
    private final ApprovalStrategyContext strategyContext;
    
    public ApprovalService(ClaimRepository claimRepository, 
                          EmployeeRepository employeeRepository,
                          ValidationService validationService,
                          BudgetService budgetService,
                          ClaimNotifier claimNotifier) {
        this.claimRepository = claimRepository;
        this.employeeRepository = employeeRepository;
        this.validationService = validationService;
        this.budgetService = budgetService;
        this.claimNotifier = claimNotifier;
        this.strategyContext = new ApprovalStrategyContext();
    }
    
    public void processApproval(ApprovalRequestDTO request) {
        LoggerUtil.logInfo("Processing approval for claim " + request.getClaimId());
        
        ExpenseClaim claim = claimRepository.findById(request.getClaimId())
                .orElseThrow(() -> new RuntimeException("Claim not found: " + request.getClaimId()));
        
        if (!validationService.hasApprovalAuthority(request.getApproverId(), claim)) {
            throw new UnauthorizedApprovalException(request.getApproverId(), 
                employeeRepository.findById(request.getApproverId()).get().getRole(), 
                request.getClaimId());
        }
        
        selectApprovalStrategy(claim);
        validationService.validateApproverHierarchy(request.getApproverId(), claim.getEmployeeId());
        
        // Use Strategy pattern to validate if this approver can approve this claim
        Employee approver = employeeRepository.getEmployeeOrThrow(request.getApproverId());
        if (!strategyContext.approve(claim, approver)) {
            LoggerUtil.logWarning("Strategy " + strategyContext.getStrategyName() + 
                                 " denied approval for claim " + request.getClaimId());
            throw new UnauthorizedApprovalException(request.getApproverId(), 
                approver.getRole(), request.getClaimId());
        }
        LoggerUtil.logInfo("Strategy " + strategyContext.getStrategyName() + " approved claim " + request.getClaimId());
        
        if (request.getStatus() == ClaimStatus.APPROVED) {
            budgetService.checkBudget(claim);
            claim.setStatus(ClaimStatus.APPROVED);
            claim.setApprovedBy(request.getApproverId());
            budgetService.updateBudgetOnApproval(claim);
            LoggerUtil.logInfo("Claim " + request.getClaimId() + " approved");
        } else if (request.getStatus() == ClaimStatus.REJECTED) {
            claim.setStatus(ClaimStatus.REJECTED);
            claim.setApprovedBy(request.getApproverId());
            LoggerUtil.logInfo("Claim " + request.getClaimId() + " rejected");
        }
        
        claimRepository.update(claim);
        claimNotifier.notifyStatusChanged(claim);
    }
    
    private void selectApprovalStrategy(ExpenseClaim claim) {
        if (claim.getAmount().doubleValue() >= 10000) {
            strategyContext.setStrategy(new HighValueApprovalStrategy());
        } else if (claim.getCategory() == com.pesu.expensesubsystem.enums.CategoryType.TRAVEL) {
            strategyContext.setStrategy(new TravelApprovalStrategy());
        } else {
            strategyContext.setStrategy(new NormalApprovalStrategy());
        }
    }
}