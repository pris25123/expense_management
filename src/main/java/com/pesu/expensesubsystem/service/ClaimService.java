package com.pesu.expensesubsystem.service;

import com.pesu.expensesubsystem.dto.SubmitClaimRequest;
import com.pesu.expensesubsystem.dto.SubmitClaimResponse;
import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.patterns.creational.ClaimFactory;
import com.pesu.expensesubsystem.patterns.creational.ClaimFactoryProducer;
import com.pesu.expensesubsystem.patterns.behavioral.ClaimNotifier;
import com.pesu.expensesubsystem.repository.ClaimRepository;
import com.pesu.expensesubsystem.repository.EmployeeRepository;
import com.pesu.expensesubsystem.utils.LoggerUtil;
import java.util.List;

public class ClaimService {
    private final ClaimRepository claimRepository;
    private final EmployeeRepository employeeRepository;
    private final ValidationService validationService;
    private final BudgetService budgetService;
    private final ClaimNotifier claimNotifier;
    
    public ClaimService(ClaimRepository claimRepository,
                       EmployeeRepository employeeRepository,
                       ValidationService validationService,
                       BudgetService budgetService,
                       ClaimNotifier claimNotifier) {
        this.claimRepository = claimRepository;
        this.employeeRepository = employeeRepository;
        this.validationService = validationService;
        this.budgetService = budgetService;
        this.claimNotifier = claimNotifier;
    }
    
    public SubmitClaimResponse submitClaim(SubmitClaimRequest request) {
        LoggerUtil.logInfo("Submitting claim for employee: " + request.getEmployeeId());
        
        Employee employee = employeeRepository.getEmployeeOrThrow(request.getEmployeeId());
        
        ClaimFactory factory = ClaimFactoryProducer.getFactory(request.getCategory());
        ExpenseClaim claim = factory.createClaim(
            request.getEmployeeId(),
            request.getAmount(),
            request.getExpenseDate(),
            request.getDescription()
        );
        
        validationService.validateTravelClaim(claim);
        budgetService.checkBudget(claim);
        
        ExpenseClaim savedClaim = claimRepository.save(claim);
        claimNotifier.notifyClaimSubmitted(savedClaim);
        
        LoggerUtil.logInfo("Claim submitted successfully. Claim ID: " + savedClaim.getClaimId());
        
        return new SubmitClaimResponse(
            savedClaim.getClaimId(),
            savedClaim.getStatus(),
            "Claim submitted successfully",
            true
        );
    }
    
    public ExpenseClaim getClaim(Long claimId) {
        return claimRepository.findById(claimId)
                .orElseThrow(() -> new RuntimeException("Claim not found: " + claimId));
    }
    
    public List<ExpenseClaim> getEmployeeClaims(String employeeId) {
        employeeRepository.getEmployeeOrThrow(employeeId);
        return claimRepository.findByEmployeeId(employeeId);
    }
}