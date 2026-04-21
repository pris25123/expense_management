package com.pesu.expensesubsystem.ui;

import com.pesu.expensesubsystem.entity.Employee;
import com.pesu.expensesubsystem.facade.ExpenseSubsystemFacade;
import com.pesu.expensesubsystem.mock.*;
import com.pesu.expensesubsystem.repository.*;

import javax.swing.*;
import java.awt.*;

/**
 * Main application entry point.
 * Initializes mock repositories, creates the Facade, and launches the Swing UI.
 */
public class ExpenseManagementApp {

    private final ExpenseSubsystemFacade facade;
    private final EmployeeRepository employeeRepository;
    private final ReceiptRepository receiptRepository;

    private String currentUserId = "EMP001";

    public ExpenseManagementApp() {
        // Initialize real repositories connecting to central database
        ClaimRepository claimRepo     = new com.pesu.expensesubsystem.adapter.ClaimRepositoryAdapter();
        EmployeeRepository empRepo    = new com.pesu.expensesubsystem.adapter.EmployeeRepositoryAdapter();
        BudgetRepository budgetRepo   = new com.pesu.expensesubsystem.adapter.BudgetRepositoryAdapter();
        AuditRepository auditRepo     = new com.pesu.expensesubsystem.adapter.AuditRepositoryAdapter();
        LeaveRepository leaveRepo     = new com.pesu.expensesubsystem.adapter.LeaveRepositoryAdapter();
        ReceiptRepository receiptRepo = new com.pesu.expensesubsystem.adapter.ReceiptRepositoryAdapter();

        this.employeeRepository = empRepo;
        this.receiptRepository = receiptRepo;

        this.facade = new ExpenseSubsystemFacade(
            claimRepo, empRepo, budgetRepo, auditRepo, leaveRepo, receiptRepo
        );

        // Seed dummy data into the real DB so the GUI operates properly
        try {
            if (!empRepo.existsById("EMP001")) {
                empRepo.save(new Employee("EMP001", "John Doe", "john@company.com", "IT", "EMPLOYEE", "MGR001"));
                empRepo.save(new Employee("MGR001", "Alice Manager", "alice@company.com", "IT", "MANAGER", "HR001"));
                empRepo.save(new Employee("HR001", "Carol HR", "carol@company.com", "HR", "HR", null));
                budgetRepo.save(new com.pesu.expensesubsystem.entity.DepartmentBudget(1, "IT", new java.math.BigDecimal("10000.00"), java.math.BigDecimal.ZERO));
            }
        } catch (Exception e) {
            System.err.println("Database seeding failed: " + e.getMessage());
        }
    }

    // ── Accessors ──────────────────────────────────────────────────

    public ExpenseSubsystemFacade getFacade() {
        return facade;
    }

    public ReceiptRepository getReceiptRepository() {
        return receiptRepository;
    }

    public String getCurrentUserId() {
        return currentUserId;
    }

    public void setCurrentUser(String userId) {
        this.currentUserId = userId;
    }

    public String getCurrentUserName() {
        try {
            return employeeRepository.findById(currentUserId)
                .map(Employee::getName).orElse("Unknown");
        } catch (Exception e) { return "Unknown"; }
    }

    public String getCurrentUserRole() {
        try {
            return employeeRepository.findById(currentUserId)
                .map(Employee::getRole).orElse("Unknown");
        } catch (Exception e) { return "Unknown"; }
    }

    public String getCurrentUserDepartment() {
        try {
            return employeeRepository.findById(currentUserId)
                .map(Employee::getDepartment).orElse("Unknown");
        } catch (Exception e) { return "Unknown"; }
    }

    // ── Launch ─────────────────────────────────────────────────────

    public void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                // Set Nimbus look and feel for a modern appearance
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        // Override Nimbus defaults with our theme
                        UIManager.put("control", UIConstants.BG_MAIN);
                        UIManager.put("nimbusBase", UIConstants.PRIMARY);
                        UIManager.put("nimbusBlueGrey", UIConstants.BG_MAIN);
                        UIManager.put("nimbusFocus", UIConstants.PRIMARY);
                        UIManager.put("nimbusLightBackground", Color.WHITE);
                        UIManager.put("nimbusSelectionBackground", UIConstants.PRIMARY);
                        UIManager.put("text", UIConstants.TEXT_PRIMARY);
                        break;
                    }
                }
            } catch (Exception e) {
                // Fall back to system look and feel
                try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
                catch (Exception ignored) {}
            }

            // Anti-aliased text rendering
            System.setProperty("awt.useSystemAAFontSettings", "on");
            System.setProperty("swing.aatext", "true");

            MainFrame frame = new MainFrame(this);
            frame.setVisible(true);
        });
    }

    // ── Main ───────────────────────────────────────────────────────

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║   Expense Management Subsystem               ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.println();

        ExpenseManagementApp app = new ExpenseManagementApp();
        app.launch();
    }
}
