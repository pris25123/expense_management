package com.pesu.expensesubsystem.facade;

import com.pesu.expensesubsystem.dto.*;
import com.pesu.expensesubsystem.entity.ExpenseClaim;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import com.pesu.expensesubsystem.exception.*;
import com.pesu.expensesubsystem.patterns.behavioral.*;
import com.pesu.expensesubsystem.patterns.structural.*;
import com.pesu.expensesubsystem.repository.*;
import com.pesu.expensesubsystem.service.*;
import com.pesu.expensesubsystem.utils.LoggerUtil;
import java.util.List;
import java.util.stream.Collectors;

/**
 * FACADE PATTERN - MAIN ENTRY POINT
 * 
 * This is the ONLY class other subsystems should interact with.
 * All dependencies (repositories) are injected from outside.
 */
public class ExpenseSubsystemFacade {
    
    private final ClaimRepository claimRepository;
    private final EmployeeRepository employeeRepository;
    private final BudgetRepository budgetRepository;
    private final AuditRepository auditRepository;
    private final LeaveRepository leaveRepository;
    private final ReceiptRepository receiptRepository;
    
    private final ClaimService claimService;
    private final ApprovalService approvalService;
    private final BudgetService budgetService;
    private final ValidationService validationService;
    private final AuditService auditService;
    private final NotificationService notificationService;
    private final PayrollSystemAdapter payrollAdapter;
    private final ClaimNotifier claimNotifier;
    
    /**
     * Constructor Injection - Other teams provide repository implementations
     * connected to the shared central database.
     */
    public ExpenseSubsystemFacade(
        ClaimRepository claimRepository,
        EmployeeRepository employeeRepository,
        BudgetRepository budgetRepository,
        AuditRepository auditRepository,
        LeaveRepository leaveRepository,
        ReceiptRepository receiptRepository
    ) {
        this.claimRepository = claimRepository;
        this.employeeRepository = employeeRepository;
        this.budgetRepository = budgetRepository;
        this.auditRepository = auditRepository;
        this.leaveRepository = leaveRepository;
        this.receiptRepository = receiptRepository;
        
        // Initialize services
        this.validationService = new ValidationService(leaveRepository, employeeRepository);
        this.budgetService = new BudgetService(budgetRepository, employeeRepository);
        this.auditService = new AuditService(auditRepository);
        this.notificationService = new NotificationService();
        
        // Initialize observer pattern
        this.claimNotifier = new ClaimNotifier();
        this.claimNotifier.attach(new EmailObserver(employeeRepository));
        this.claimNotifier.attach(new AuditObserver(auditRepository));
        
        // Initialize services that depend on notifier
        this.claimService = new ClaimService(
            claimRepository, employeeRepository, 
            validationService, budgetService, claimNotifier
        );
        
        this.approvalService = new ApprovalService(
            claimRepository, employeeRepository, 
            validationService, budgetService, claimNotifier
        );
        
        // Initialize adapter for payroll
        this.payrollAdapter = new PayrollSystemAdapter(new ExternalPayrollAPI());
    }
    
    // ==================== EMPLOYEE METHODS ====================
    
    public SubmitClaimResponse submitClaim(SubmitClaimRequest request) {
        LoggerUtil.logInfo("FACADE: submitClaim for " + request.getEmployeeId());
        try {
            return claimService.submitClaim(request);
        } catch (InvalidEmployeeIdException e) {
            auditService.logException(request.getEmployeeId(), e);
            notificationService.sendNotification("ADMIN", "Invalid employee: " + request.getEmployeeId());
            throw e;
        } catch (BudgetExceededException e) {
            auditService.logException(request.getEmployeeId(), e);
            notificationService.notifyFinance(
                employeeRepository.findById(request.getEmployeeId()).get().getDepartment(),
                "Budget exceeded"
            );
            throw e;
        } catch (TravelValidationFailedException e) {
            auditService.logException(request.getEmployeeId(), e);
            notificationService.notifyHR("Travel validation failed for " + request.getEmployeeId());
            throw e;
        }
    }
    
    public List<ClaimSummaryDTO> viewMyClaims(String employeeId) {
        LoggerUtil.logInfo("FACADE: viewMyClaims for " + employeeId);
        return claimService.getEmployeeClaims(employeeId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    // ==================== MANAGER METHODS ====================
    
    public List<ClaimSummaryDTO> viewPendingClaims(String managerId) {
        employeeRepository.getEmployeeOrThrow(managerId);
        return claimRepository.findByStatus(ClaimStatus.PENDING).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public void processApproval(ApprovalRequestDTO request) {
        LoggerUtil.logInfo("FACADE: processApproval for claim " + request.getClaimId());
        try {
            approvalService.processApproval(request);
            if (request.getStatus() == ClaimStatus.APPROVED) {
                ExpenseClaim claim = claimService.getClaim(request.getClaimId());
                PayrollDataDTO payrollData = new PayrollDataDTO(
                    claim.getEmployeeId(), claim.getClaimId(), claim.getAmount()
                );
                payrollAdapter.sendReimbursement(payrollData);
            }
        } catch (UnauthorizedApprovalException e) {
            auditService.logSecurityAlert(request.getApproverId(), e.getMessage());
            notificationService.notifySecurity(e.getMessage());
            throw e;
        } catch (InvalidApproverHierarchyException e) {
            auditService.logException(request.getApproverId(), e);
            notificationService.notifyHR("Hierarchy error: " + e.getMessage());
            throw e;
        }
    }
    
    // ==================== HR METHODS ====================
    
    public List<ClaimSummaryDTO> getTimedOutClaims() {
        return claimRepository.findByStatus(ClaimStatus.PENDING).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public void reassignTimedOutClaim(Long claimId, String newApproverId) {
        ExpenseClaim claim = claimService.getClaim(claimId);
        claim.setStatus(ClaimStatus.TIMEOUT_REASSIGNED);
        claimRepository.update(claim);
        notificationService.sendNotification(newApproverId, "Claim #" + claimId + " reassigned to you");
    }
    
    // ==================== PAYROLL INTEGRATION ====================
    
    public List<PayrollDataDTO> getApprovedClaimsForPayroll(String fromDate, String toDate) {
        return claimRepository.findByStatus(ClaimStatus.APPROVED).stream()
                .map(claim -> new PayrollDataDTO(claim.getEmployeeId(), claim.getClaimId(), claim.getAmount()))
                .collect(Collectors.toList());
    }
    
    public boolean isPayrollAvailable() { return payrollAdapter.isAvailable(); }
    
    // ==================== UTILITY METHODS ====================
    
    public String getDepartmentBudgetInfo(String departmentName) {
        var budget = budgetRepository.findByDepartment(departmentName);
        return budget.map(b -> String.format("Dept: %s, Budget: %s, Spent: %s, Remaining: %s",
            departmentName, b.getBudgetLimit(), b.getCurrentSpent(), b.getRemainingBudget()))
            .orElse("Department not found: " + departmentName);
    }
    
    public List<com.pesu.expensesubsystem.entity.AuditLog> getAuditLogs(String employeeId) {
        return auditRepository.findByEmployeeId(employeeId);
    }
    
    private ClaimSummaryDTO convertToDTO(ExpenseClaim claim) {
        return new ClaimSummaryDTO(
            claim.getClaimId(), claim.getEmployeeId(), claim.getAmount(),
            claim.getStatus(), claim.getCategory(), claim.getSubmissionDate()
        );
    }
}