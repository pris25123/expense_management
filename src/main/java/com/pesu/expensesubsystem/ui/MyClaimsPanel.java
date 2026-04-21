package com.pesu.expensesubsystem.ui;

import com.pesu.expensesubsystem.dto.ClaimSummaryDTO;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.util.List;

/**
 * Panel showing all claims for the currently logged-in employee.
 */
public class MyClaimsPanel extends JPanel {

    private final ExpenseManagementApp app;
    private DefaultTableModel tableModel;
    private JTable claimsTable;
    private JLabel summaryLabel;

    public MyClaimsPanel(ExpenseManagementApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 16));
        setBackground(UIConstants.BG_MAIN);
        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JLabel title = UIConstants.createSectionTitle("\u2630  My Claims");
        header.add(title, BorderLayout.WEST);

        summaryLabel = new JLabel();
        summaryLabel.setFont(UIConstants.FONT_BODY);
        summaryLabel.setForeground(UIConstants.TEXT_MUTED);
        header.add(summaryLabel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);

        // Table card
        JPanel card = UIConstants.createCard();
        card.setLayout(new BorderLayout());

        String[] columns = {"Claim ID", "Category", "Amount ($)", "Submission Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };

        claimsTable = new JTable(tableModel);
        UIConstants.styleTable(claimsTable);

        // Custom status renderer
        claimsTable.getColumnModel().getColumn(4).setCellRenderer(new StatusCellRenderer());

        // Column widths
        claimsTable.getColumnModel().getColumn(0).setPreferredWidth(80);
        claimsTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        claimsTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        claimsTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        claimsTable.getColumnModel().getColumn(4).setPreferredWidth(120);

        JScrollPane scrollPane = UIConstants.createStyledScrollPane(claimsTable);
        card.add(scrollPane, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);

        try {
            List<ClaimSummaryDTO> claims = app.getFacade().viewMyClaims(app.getCurrentUserId());
            for (ClaimSummaryDTO c : claims) {
                tableModel.addRow(new Object[]{
                    c.getClaimId(),
                    c.getCategory().getDisplayName(),
                    "$" + c.getAmount().toPlainString(),
                    c.getSubmissionDate().toString(),
                    c.getStatus().name()
                });
            }
            summaryLabel.setText("Showing " + claims.size() + " claim(s) for " + app.getCurrentUserId());
        } catch (Exception e) {
            summaryLabel.setText("Error loading claims: " + e.getMessage());
        }
    }

    /** Custom cell renderer for status column */
    private static class StatusCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {

            String status = value != null ? value.toString() : "";
            JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 5));
            panel.setOpaque(true);
            panel.setBackground(isSelected ? UIConstants.PRIMARY_LIGHT : Color.WHITE);

            JLabel badge = UIConstants.createStatusBadge(status);
            panel.add(badge);
            return panel;
        }
    }
}
