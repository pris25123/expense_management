package com.pesu.expensesubsystem.ui;

import com.pesu.expensesubsystem.dto.ApprovalRequestDTO;
import com.pesu.expensesubsystem.dto.ClaimSummaryDTO;
import com.pesu.expensesubsystem.enums.ClaimStatus;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Panel for managers and HR to approve or reject pending claims.
 */
public class ApprovalPanel extends JPanel {

    private final ExpenseManagementApp app;
    private DefaultTableModel tableModel;
    private JTable pendingTable;
    private JLabel summaryLabel;
    private JPanel actionPanel;

    public ApprovalPanel(ExpenseManagementApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 16));
        setBackground(UIConstants.BG_MAIN);
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = UIConstants.createSectionTitle("\u2714  Approval Queue");
        header.add(title, BorderLayout.WEST);

        summaryLabel = new JLabel();
        summaryLabel.setFont(UIConstants.FONT_BODY);
        summaryLabel.setForeground(UIConstants.TEXT_MUTED);
        header.add(summaryLabel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Main content
        JPanel mainContent = new JPanel(new BorderLayout(0, 16));
        mainContent.setOpaque(false);

        // Table card
        JPanel tableCard = UIConstants.createCard();
        tableCard.setLayout(new BorderLayout());

        String[] columns = {"Claim ID", "Employee", "Category", "Amount ($)", "Date", "Status", "Documents"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        pendingTable = new JTable(tableModel);
        UIConstants.styleTable(pendingTable);
        pendingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Status renderer
        pendingTable.getColumnModel().getColumn(5).setCellRenderer(new StatusRenderer());

        // Document click listener
        pendingTable.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                int col = pendingTable.columnAtPoint(e.getPoint());
                int row = pendingTable.rowAtPoint(e.getPoint());
                if (col == 6 && row >= 0) {
                    Long claimId = (Long) tableModel.getValueAt(pendingTable.convertRowIndexToModel(row), 0);
                    java.util.List<com.pesu.expensesubsystem.entity.Receipt> receipts = app.getReceiptRepository().findByClaimId(claimId);
                    for (com.pesu.expensesubsystem.entity.Receipt r : receipts) {
                        try {
                            java.io.File file = new java.io.File(r.getFilePath());
                            if (file.exists()) {
                                java.awt.Desktop.getDesktop().open(file);
                            } else {
                                JOptionPane.showMessageDialog(ApprovalPanel.this, "File not found: " + file.getAbsolutePath());
                            }
                        } catch (Exception ex) {
                            JOptionPane.showMessageDialog(ApprovalPanel.this, "Could not open file: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                }
            }
        });

        pendingTable.getColumnModel().getColumn(0).setPreferredWidth(70);
        pendingTable.getColumnModel().getColumn(1).setPreferredWidth(90);
        pendingTable.getColumnModel().getColumn(2).setPreferredWidth(100);
        pendingTable.getColumnModel().getColumn(3).setPreferredWidth(90);
        pendingTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        pendingTable.getColumnModel().getColumn(5).setPreferredWidth(100);
        pendingTable.getColumnModel().getColumn(6).setPreferredWidth(150);

        JScrollPane scrollPane = UIConstants.createStyledScrollPane(pendingTable);
        tableCard.add(scrollPane, BorderLayout.CENTER);

        mainContent.add(tableCard, BorderLayout.CENTER);

        // Action panel at bottom
        actionPanel = new JPanel(new BorderLayout());
        actionPanel.setOpaque(false);

        JPanel actionCard = UIConstants.createCard();
        actionCard.setLayout(new BorderLayout(16, 0));
        actionCard.setPreferredSize(new Dimension(0, 100));

        JPanel leftInfo = new JPanel();
        leftInfo.setLayout(new BoxLayout(leftInfo, BoxLayout.Y_AXIS));
        leftInfo.setOpaque(false);

        JLabel actionTitle = new JLabel("Select a claim and choose an action:");
        actionTitle.setFont(UIConstants.FONT_HEADING);
        actionTitle.setForeground(UIConstants.TEXT_PRIMARY);
        leftInfo.add(actionTitle);
        leftInfo.add(Box.createVerticalStrut(4));

        JLabel actionHint = new JLabel("Review the claim details before approving or rejecting");
        actionHint.setFont(UIConstants.FONT_SMALL);
        actionHint.setForeground(UIConstants.TEXT_MUTED);
        leftInfo.add(actionHint);

        actionCard.add(leftInfo, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setOpaque(false);

        JTextField commentsField = UIConstants.createTextField("Add comments...");
        commentsField.setPreferredSize(new Dimension(200, UIConstants.INPUT_HEIGHT));
        btnPanel.add(commentsField);

        JButton approveBtn = UIConstants.createSuccessButton("\u2714  Approve");
        approveBtn.setPreferredSize(new Dimension(130, UIConstants.BUTTON_HEIGHT));
        approveBtn.addActionListener(e -> handleAction(ClaimStatus.APPROVED, commentsField.getText()));
        btnPanel.add(approveBtn);

        JButton rejectBtn = UIConstants.createDangerButton("\u2716  Reject");
        rejectBtn.setPreferredSize(new Dimension(130, UIConstants.BUTTON_HEIGHT));
        rejectBtn.addActionListener(e -> handleAction(ClaimStatus.REJECTED, commentsField.getText()));
        btnPanel.add(rejectBtn);

        actionCard.add(btnPanel, BorderLayout.EAST);
        actionPanel.add(actionCard, BorderLayout.CENTER);

        mainContent.add(actionPanel, BorderLayout.SOUTH);
        add(mainContent, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);

        try {
            // Check if current user is manager or HR
            String role = app.getCurrentUserRole();
            if (!"MANAGER".equalsIgnoreCase(role) && !"HR".equalsIgnoreCase(role)) {
                summaryLabel.setText("\u26A0 You need MANAGER or HR role to approve claims");
                summaryLabel.setForeground(UIConstants.WARNING);
                actionPanel.setVisible(false);
                return;
            }
            actionPanel.setVisible(true);

            List<ClaimSummaryDTO> pending = app.getFacade().viewPendingClaims(app.getCurrentUserId());
            for (ClaimSummaryDTO c : pending) {
                // Fetch receipts from backend
                java.util.List<com.pesu.expensesubsystem.entity.Receipt> receipts = app.getReceiptRepository().findByClaimId(c.getClaimId());
                String docs = receipts.isEmpty() ? "None" : "<html><a href=\"#\">" + receipts.stream()
                        .map(com.pesu.expensesubsystem.entity.Receipt::getFileName)
                        .reduce((a, b) -> a + ", " + b).orElse("") + "</a></html>";
                        
                tableModel.addRow(new Object[]{
                    c.getClaimId(),
                    c.getEmployeeId(),
                    c.getCategory().getDisplayName(),
                    "$" + c.getAmount().toPlainString(),
                    c.getSubmissionDate().toString(),
                    c.getStatus().name(),
                    docs
                });
            }
            summaryLabel.setText(pending.size() + " pending claim(s) awaiting your approval");
            summaryLabel.setForeground(UIConstants.TEXT_MUTED);
        } catch (Exception e) {
            summaryLabel.setText("Error: " + e.getMessage());
            summaryLabel.setForeground(UIConstants.DANGER);
        }
    }

    private void handleAction(ClaimStatus decision, String comments) {
        int selectedRow = pendingTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                "Please select a claim from the table first.",
                "No Claim Selected", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Long claimId = (Long) tableModel.getValueAt(selectedRow, 0);
        String action = decision == ClaimStatus.APPROVED ? "approve" : "reject";

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to " + action + " Claim #" + claimId + "?",
            "Confirm " + action.substring(0, 1).toUpperCase() + action.substring(1),
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);

        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            ApprovalRequestDTO request = new ApprovalRequestDTO(
                claimId,
                app.getCurrentUserId(),
                decision,
                comments.isEmpty() ? (action + "d by " + app.getCurrentUserName()) : comments
            );
            app.getFacade().processApproval(request);

            JOptionPane.showMessageDialog(this,
                "Claim #" + claimId + " has been " + action + "d successfully!",
                "Success", JOptionPane.INFORMATION_MESSAGE);

            refresh();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                "Action failed: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Custom renderer for status column */
    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            String status = value != null ? value.toString() : "";
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? UIConstants.PRIMARY_LIGHT : Color.WHITE);
            panel.add(UIConstants.createStatusBadge(status));
            return panel;
        }
    }
}
