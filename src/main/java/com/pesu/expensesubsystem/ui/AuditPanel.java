package com.pesu.expensesubsystem.ui;

import com.pesu.expensesubsystem.entity.AuditLog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Panel displaying the audit trail for the current employee.
 */
public class AuditPanel extends JPanel {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ExpenseManagementApp app;
    private DefaultTableModel tableModel;
    private JTable auditTable;
    private JLabel summaryLabel;

    public AuditPanel(ExpenseManagementApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 16));
        setBackground(UIConstants.BG_MAIN);
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = UIConstants.createSectionTitle("\u2637  Audit Log");
        header.add(title, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        summaryLabel = new JLabel();
        summaryLabel.setFont(UIConstants.FONT_BODY);
        summaryLabel.setForeground(UIConstants.TEXT_MUTED);
        rightPanel.add(summaryLabel);

        JButton refreshBtn = UIConstants.createPrimaryButton("\u21BB  Refresh");
        refreshBtn.setPreferredSize(new Dimension(120, UIConstants.BUTTON_HEIGHT));
        refreshBtn.addActionListener(e -> refresh());
        rightPanel.add(refreshBtn);

        header.add(rightPanel, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table card
        JPanel card = UIConstants.createCard();
        card.setLayout(new BorderLayout());

        String[] columns = {"Log ID", "Timestamp", "Employee", "Action", "Details", "Claim ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        auditTable = new JTable(tableModel);
        UIConstants.styleTable(auditTable);

        // Custom renderer for the Action column
        auditTable.getColumnModel().getColumn(3).setCellRenderer(new ActionCellRenderer());

        // Column widths
        auditTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        auditTable.getColumnModel().getColumn(1).setPreferredWidth(150);
        auditTable.getColumnModel().getColumn(2).setPreferredWidth(80);
        auditTable.getColumnModel().getColumn(3).setPreferredWidth(160);
        auditTable.getColumnModel().getColumn(4).setPreferredWidth(300);
        auditTable.getColumnModel().getColumn(5).setPreferredWidth(70);

        JScrollPane scrollPane = UIConstants.createStyledScrollPane(auditTable);
        card.add(scrollPane, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        // Info bar at bottom
        JPanel infoBar = UIConstants.createCard();
        infoBar.setLayout(new BorderLayout());
        infoBar.setPreferredSize(new Dimension(0, 60));

        JLabel infoIcon = new JLabel("\u24D8");
        infoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        infoIcon.setForeground(UIConstants.INFO);
        infoIcon.setBorder(new EmptyBorder(0, 0, 0, 8));
        infoBar.add(infoIcon, BorderLayout.WEST);

        JTextArea infoText = new JTextArea(
            "All actions are automatically logged for compliance and auditing purposes. " +
            "Logs include claim submissions, approvals, rejections, and system events. " +
            "Contact your administrator for log retention policies."
        );
        infoText.setFont(UIConstants.FONT_SMALL);
        infoText.setForeground(UIConstants.TEXT_SECONDARY);
        infoText.setOpaque(false);
        infoText.setEditable(false);
        infoText.setLineWrap(true);
        infoText.setWrapStyleWord(true);
        infoBar.add(infoText, BorderLayout.CENTER);

        add(infoBar, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);

        try {
            List<AuditLog> logs = app.getFacade().getAuditLogs(app.getCurrentUserId());
            for (AuditLog log : logs) {
                tableModel.addRow(new Object[]{
                    log.getLogId(),
                    log.getTimestamp().format(FORMATTER),
                    log.getEmployeeId(),
                    log.getAction().name(),
                    log.getDetails(),
                    log.getClaimId() != null ? log.getClaimId() : "—"
                });
            }
            summaryLabel.setText(logs.size() + " audit entries for " + app.getCurrentUserId());
        } catch (Exception e) {
            summaryLabel.setText("Error: " + e.getMessage());
        }
    }

    /** Color-coded action column renderer */
    private static class ActionCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            String action = value != null ? value.toString() : "";
            setFont(UIConstants.FONT_BODY_BOLD);
            setHorizontalAlignment(SwingConstants.CENTER);

            if (!isSelected) {
                switch (action) {
                    case "CLAIM_SUBMITTED":
                        setForeground(UIConstants.INFO);
                        setBackground(UIConstants.INFO_LIGHT);
                        break;
                    case "CLAIM_APPROVED":
                        setForeground(new Color(6, 95, 70));
                        setBackground(UIConstants.SUCCESS_LIGHT);
                        break;
                    case "CLAIM_REJECTED":
                        setForeground(new Color(153, 27, 27));
                        setBackground(UIConstants.DANGER_LIGHT);
                        break;
                    case "EXCEPTION_OCCURRED":
                    case "UNAUTHORIZED_ACCESS":
                        setForeground(UIConstants.DANGER);
                        setBackground(UIConstants.DANGER_LIGHT);
                        break;
                    default:
                        setForeground(UIConstants.TEXT_SECONDARY);
                        setBackground(Color.WHITE);
                        break;
                }
            }
            return this;
        }
    }
}
