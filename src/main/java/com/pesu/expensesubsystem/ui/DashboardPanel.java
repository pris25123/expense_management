package com.pesu.expensesubsystem.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dashboard panel showing key stats and recent activity.
 */
public class DashboardPanel extends JPanel {

    private final ExpenseManagementApp app;
    private JPanel statsRow;
    private JPanel recentClaimsPanel;
    private JPanel systemInfoPanel;

    public DashboardPanel(ExpenseManagementApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 20));
        setBackground(UIConstants.BG_MAIN);
        setBorder(new EmptyBorder(0, 0, 0, 0));
        buildUI();
    }

    private void buildUI() {
        // Stats cards row
        statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        add(statsRow, BorderLayout.NORTH);

        // Center: two-column layout
        JPanel centerPanel = new JPanel(new GridLayout(1, 2, 16, 0));
        centerPanel.setOpaque(false);

        recentClaimsPanel = new JPanel(new BorderLayout());
        recentClaimsPanel.setOpaque(false);
        centerPanel.add(recentClaimsPanel);

        systemInfoPanel = new JPanel(new BorderLayout());
        systemInfoPanel.setOpaque(false);
        centerPanel.add(systemInfoPanel);

        add(centerPanel, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        // ─── Stat Cards ───
        statsRow.removeAll();

        int totalClaims = 0;
        int pendingClaims = 0;
        int approvedClaims = 0;
        String budgetRemaining = "N/A";

        try {
            var allClaims = app.getFacade().viewMyClaims(app.getCurrentUserId());
            totalClaims = allClaims.size();
            pendingClaims = (int) allClaims.stream()
                .filter(c -> c.getStatus().isPending()).count();
            approvedClaims = (int) allClaims.stream()
                .filter(c -> c.getStatus().isApproved()).count();
        } catch (Exception ignored) {}

        try {
            String info = app.getFacade().getDepartmentBudgetInfo("IT");
            if (info.contains("Remaining:")) {
                budgetRemaining = "$" + info.split("Remaining: ")[1].trim();
            }
        } catch (Exception ignored) {}

        statsRow.add(createStatCard("Total Claims",    String.valueOf(totalClaims),    UIConstants.PRIMARY,  "\u2630"));
        statsRow.add(createStatCard("Pending",         String.valueOf(pendingClaims),  UIConstants.WARNING,  "\u23F3"));
        statsRow.add(createStatCard("Approved",        String.valueOf(approvedClaims), UIConstants.SUCCESS,  "\u2714"));
        statsRow.add(createStatCard("IT Budget Left",  budgetRemaining,                UIConstants.INFO,     "\u25CE"));

        // ─── Recent Claims Card ───
        recentClaimsPanel.removeAll();
        JPanel recentCard = UIConstants.createCard();
        recentCard.setLayout(new BorderLayout(0, 12));

        JLabel recentTitle = new JLabel("\u2630  Recent Claims");
        recentTitle.setFont(UIConstants.FONT_HEADING);
        recentTitle.setForeground(UIConstants.TEXT_PRIMARY);
        recentCard.add(recentTitle, BorderLayout.NORTH);

        JPanel claimsList = new JPanel();
        claimsList.setLayout(new BoxLayout(claimsList, BoxLayout.Y_AXIS));
        claimsList.setOpaque(false);

        try {
            var claims = app.getFacade().viewMyClaims(app.getCurrentUserId());
            if (claims.isEmpty()) {
                JLabel empty = new JLabel("No claims submitted yet.");
                empty.setFont(UIConstants.FONT_BODY);
                empty.setForeground(UIConstants.TEXT_MUTED);
                claimsList.add(empty);
            } else {
                int limit = Math.min(claims.size(), 5);
                for (int i = 0; i < limit; i++) {
                    var claim = claims.get(i);
                    JPanel row = new JPanel(new BorderLayout(8, 0));
                    row.setOpaque(false);
                    row.setBorder(new EmptyBorder(8, 0, 8, 0));
                    row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));

                    JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                    left.setOpaque(false);

                    JLabel idLabel = new JLabel("Claim #" + claim.getClaimId());
                    idLabel.setFont(UIConstants.FONT_BODY_BOLD);
                    idLabel.setForeground(UIConstants.TEXT_PRIMARY);
                    left.add(idLabel);

                    left.add(Box.createHorizontalStrut(12));

                    JLabel catLabel = new JLabel(claim.getCategory().getDisplayName());
                    catLabel.setFont(UIConstants.FONT_SMALL);
                    catLabel.setForeground(UIConstants.TEXT_MUTED);
                    left.add(catLabel);

                    row.add(left, BorderLayout.WEST);

                    JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
                    right.setOpaque(false);

                    JLabel amtLabel = new JLabel("$" + claim.getAmount());
                    amtLabel.setFont(UIConstants.FONT_BODY_BOLD);
                    amtLabel.setForeground(UIConstants.TEXT_PRIMARY);
                    right.add(amtLabel);

                    right.add(UIConstants.createStatusBadge(claim.getStatus().name()));
                    row.add(right, BorderLayout.EAST);

                    claimsList.add(row);

                    if (i < limit - 1) {
                        JSeparator sep = new JSeparator();
                        sep.setForeground(UIConstants.DIVIDER);
                        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
                        claimsList.add(sep);
                    }
                }
            }
        } catch (Exception e) {
            JLabel errorLabel = new JLabel("Unable to load claims.");
            errorLabel.setFont(UIConstants.FONT_BODY);
            errorLabel.setForeground(UIConstants.DANGER);
            claimsList.add(errorLabel);
        }

        JScrollPane scrollPane = new JScrollPane(claimsList);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setOpaque(false);
        recentCard.add(scrollPane, BorderLayout.CENTER);
        recentClaimsPanel.add(recentCard, BorderLayout.CENTER);

        // ─── System Info Card ───
        systemInfoPanel.removeAll();
        JPanel sysCard = UIConstants.createCard();
        sysCard.setLayout(new BorderLayout(0, 12));

        JLabel sysTitle = new JLabel("\u2699  System Status");
        sysTitle.setFont(UIConstants.FONT_HEADING);
        sysTitle.setForeground(UIConstants.TEXT_PRIMARY);
        sysCard.add(sysTitle, BorderLayout.NORTH);

        JPanel sysContent = new JPanel();
        sysContent.setLayout(new BoxLayout(sysContent, BoxLayout.Y_AXIS));
        sysContent.setOpaque(false);

        boolean payrollAvail = false;
        try { payrollAvail = app.getFacade().isPayrollAvailable(); } catch (Exception ignored) {}

        sysContent.add(createInfoRow("Current User", app.getCurrentUserName()));
        sysContent.add(createInfoRow("Role", app.getCurrentUserRole()));
        sysContent.add(createInfoRow("Department", app.getCurrentUserDepartment()));
        sysContent.add(createInfoRow("Payroll System", payrollAvail ? "\u2705 Online" : "\u274C Offline"));
        sysContent.add(createInfoRow("Database", "\u2705 Connected"));

        sysContent.add(Box.createVerticalStrut(16));

        JLabel activityTitle = new JLabel("Activity");
        activityTitle.setFont(UIConstants.FONT_BODY_BOLD);
        activityTitle.setForeground(UIConstants.TEXT_PRIMARY);
        sysContent.add(activityTitle);
        sysContent.add(Box.createVerticalStrut(6));

        sysContent.add(createInfoRow("Last Login", java.time.LocalDate.now().toString()));
        sysContent.add(createInfoRow("Session", "\u2705 Active"));

        sysCard.add(sysContent, BorderLayout.CENTER);
        systemInfoPanel.add(sysCard, BorderLayout.CENTER);

        revalidate();
        repaint();
    }

    // ── Helpers ────────────────────────────────────────────────────

    private JPanel createStatCard(String title, String value, Color accentColor, String icon) {
        JPanel card = UIConstants.createCard();
        card.setLayout(new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(0, 110));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLabel.setForeground(accentColor);
        top.add(iconLabel, BorderLayout.WEST);

        card.add(top, BorderLayout.NORTH);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setOpaque(false);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(UIConstants.FONT_TITLE);
        valueLabel.setForeground(UIConstants.TEXT_PRIMARY);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(valueLabel);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UIConstants.FONT_SMALL);
        titleLabel.setForeground(UIConstants.TEXT_MUTED);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        bottom.add(titleLabel);

        card.add(bottom, BorderLayout.CENTER);
        return card;
    }

    private JPanel createInfoRow(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setBorder(new EmptyBorder(4, 0, 4, 0));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));

        JLabel lbl = new JLabel(label);
        lbl.setFont(UIConstants.FONT_BODY);
        lbl.setForeground(UIConstants.TEXT_MUTED);
        row.add(lbl, BorderLayout.WEST);

        JLabel val = new JLabel(value);
        val.setFont(UIConstants.FONT_BODY_BOLD);
        val.setForeground(UIConstants.TEXT_PRIMARY);
        row.add(val, BorderLayout.EAST);

        return row;
    }
}
