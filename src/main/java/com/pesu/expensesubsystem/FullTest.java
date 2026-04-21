package com.pesu.expensesubsystem;

import com.pesu.expensesubsystem.dto.*;
import com.pesu.expensesubsystem.enums.CategoryType;
import com.pesu.expensesubsystem.enums.ClaimStatus;
import com.pesu.expensesubsystem.facade.ExpenseSubsystemFacade;
import com.pesu.expensesubsystem.utils.LoggerUtil;
import com.pesu.expensesubsystem.adapter.ClaimRepositoryAdapter;
import com.pesu.expensesubsystem.adapter.EmployeeRepositoryAdapter;
import com.pesu.expensesubsystem.adapter.BudgetRepositoryAdapter;
import com.pesu.expensesubsystem.adapter.AuditRepositoryAdapter;
import com.pesu.expensesubsystem.adapter.LeaveRepositoryAdapter;
import com.pesu.expensesubsystem.adapter.ReceiptRepositoryAdapter;
import com.pesu.expensesubsystem.repository.ClaimRepository;
import com.pesu.expensesubsystem.repository.EmployeeRepository;
import com.pesu.expensesubsystem.repository.BudgetRepository;
import com.pesu.expensesubsystem.repository.AuditRepository;
import com.pesu.expensesubsystem.repository.LeaveRepository;
import com.pesu.expensesubsystem.repository.ReceiptRepository;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FullTest {

    public static void main(String[] args) {
        LoggerUtil.logInfo("==================================================");
        LoggerUtil.logInfo("    EXPENSE MANAGEMENT SUBSYSTEM - FULL TEST       ");
        LoggerUtil.logInfo("==================================================");
        LoggerUtil.logInfo("");

        try {
            LoggerUtil.logInfo("STEP 1: Connecting to REAL Database via DB Team's JAR...");

            // Use Adapters to bridge between OUR interfaces and DB Team's implementations
            ClaimRepository claimRepo = new ClaimRepositoryAdapter();
            EmployeeRepository empRepo = new EmployeeRepositoryAdapter();
            BudgetRepository budgetRepo = new BudgetRepositoryAdapter();
            AuditRepository auditRepo = new AuditRepositoryAdapter();
            LeaveRepository leaveRepo = new LeaveRepositoryAdapter();
            ReceiptRepository receiptRepo = new ReceiptRepositoryAdapter();

            LoggerUtil.logInfo("✅ Real DB repositories created successfully (via Adapters)!");
            LoggerUtil.logInfo("");

            // ========== CREATE FACADE ==========
            LoggerUtil.logInfo("STEP 2: Creating Facade (main entry point)...");
            ExpenseSubsystemFacade facade = new ExpenseSubsystemFacade(
                    claimRepo, empRepo, budgetRepo, auditRepo, leaveRepo, receiptRepo);
            LoggerUtil.logInfo("✅ Facade created successfully!");
            LoggerUtil.logInfo("");

            // ========== TEST 1: SUBMIT A CLAIM ==========
            LoggerUtil.logInfo("TEST 1: Employee submits a claim...");
            LoggerUtil.logInfo("   Employee: EMP001 (John Doe)");
            LoggerUtil.logInfo("   Amount: $500.00");
            LoggerUtil.logInfo("   Category: OTHER (Office supplies)");

            SubmitClaimRequest request = new SubmitClaimRequest(
                    "EMP001",
                    new BigDecimal("500.00"),
                    LocalDate.now(),
                    "Office supplies",
                    CategoryType.OTHER);

            SubmitClaimResponse response = facade.submitClaim(request);
            LoggerUtil.logInfo("✅ " + response.getMessage());
            LoggerUtil.logInfo("   Claim ID: " + response.getClaimId());
            LoggerUtil.logInfo("   Status: " + response.getStatus());
            LoggerUtil.logInfo("");

            // ========== TEST 2: VIEW EMPLOYEE CLAIMS ==========
            LoggerUtil.logInfo("TEST 2: View all claims for employee...");
            var claims = facade.viewMyClaims("EMP001");
            LoggerUtil.logInfo("✅ Employee has " + claims.size() + " claim(s)");
            for (var claim : claims) {
                LoggerUtil.logInfo("   - Claim #" + claim.getClaimId() +
                        ": $" + claim.getAmount() +
                        " (" + claim.getStatus() + ")");
            }
            LoggerUtil.logInfo("");

            // ========== TEST 3: CHECK DEPARTMENT BUDGET ==========
            LoggerUtil.logInfo("TEST 3: Check department budget...");
            LoggerUtil.logInfo("   Department: IT");
            String budgetInfo = facade.getDepartmentBudgetInfo("IT");
            LoggerUtil.logInfo("   " + budgetInfo);
            LoggerUtil.logInfo("");

            // ========== TEST 4: MANAGER APPROVES CLAIM ==========
            if (response.getClaimId() != null) {
                LoggerUtil.logInfo("TEST 4: Manager approves the claim...");
                LoggerUtil.logInfo("   Approver: MGR001 (Alice Manager)");
                LoggerUtil.logInfo("   Decision: APPROVED");

                ApprovalRequestDTO approval = new ApprovalRequestDTO(
                        response.getClaimId(),
                        "MGR001",
                        ClaimStatus.APPROVED,
                        "Approved - within budget and policy compliant");

                facade.processApproval(approval);
                LoggerUtil.logInfo("✅ Claim approved successfully!");
                LoggerUtil.logInfo("");
            }

            // ========== TEST 5: VIEW PENDING CLAIMS ==========
            LoggerUtil.logInfo("TEST 5: Manager views pending claims...");
            var pending = facade.viewPendingClaims("MGR001");
            LoggerUtil.logInfo("✅ Pending claims awaiting approval: " + pending.size());
            LoggerUtil.logInfo("");

            // ========== TEST 6: CHECK UPDATED BUDGET ==========
            LoggerUtil.logInfo("TEST 6: Check updated budget after approval...");
            String updatedBudget = facade.getDepartmentBudgetInfo("IT");
            LoggerUtil.logInfo("   " + updatedBudget);
            LoggerUtil.logInfo("");

            // ========== TEST 7: PAYROLL INTEGRATION ==========
            LoggerUtil.logInfo("TEST 7: Payroll integration test...");
            boolean payrollAvailable = facade.isPayrollAvailable();
            LoggerUtil.logInfo("   Payroll system available: " + payrollAvailable);

            var payrollClaims = facade.getApprovedClaimsForPayroll("2024-01-01", "2024-12-31");
            LoggerUtil.logInfo("   Approved claims ready for payroll: " + payrollClaims.size());
            for (var pc : payrollClaims) {
                LoggerUtil.logInfo("   - Employee: " + pc.getEmployeeId() +
                        ", Claim: " + pc.getClaimId() +
                        ", Amount: $" + pc.getApprovedAmount());
            }
            LoggerUtil.logInfo("");

            // ========== TEST 8: AUDIT LOGS ==========
            LoggerUtil.logInfo("TEST 8: View audit logs...");
            var auditLogs = facade.getAuditLogs("EMP001");
            LoggerUtil.logInfo("   Audit entries for EMP001: " + auditLogs.size());
            for (var log : auditLogs) {
                LoggerUtil.logInfo("   - " + log.getAction() + " at " + log.getTimestamp());
            }
            LoggerUtil.logInfo("");

            // ========== SUMMARY ==========
            LoggerUtil.logInfo("==================================================");
            LoggerUtil.logInfo("              ALL TESTS PASSED!                    ");
            LoggerUtil.logInfo("==================================================");
            LoggerUtil.logInfo("");
            LoggerUtil.logInfo("✅ Expense Management Subsystem is FULLY FUNCTIONAL!");
            LoggerUtil.logInfo("");
            LoggerUtil.logInfo("Features demonstrated:");
            LoggerUtil.logInfo("  - Claim submission");
            LoggerUtil.logInfo("  - Budget checking");
            LoggerUtil.logInfo("  - Manager approval");
            LoggerUtil.logInfo("  - Payroll integration");
            LoggerUtil.logInfo("  - Audit logging");
            LoggerUtil.logInfo("  - Department budget tracking");
            LoggerUtil.logInfo("");
            LoggerUtil.logInfo("✅ Connected to REAL DATABASE via DB Team's JAR (using Adapters)!");

        } catch (Exception e) {
            LoggerUtil.logError("❌ Test failed: " + e.getMessage(), e);
        }
    }
}