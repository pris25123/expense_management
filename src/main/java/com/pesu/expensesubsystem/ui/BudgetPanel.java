package com.pesu.expensesubsystem.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;

/**
 * Panel displaying department budget information with a visual progress bar.
 */
public class BudgetPanel extends JPanel {

    private final ExpenseManagementApp app;
    private JPanel budgetCardsPanel;

    public BudgetPanel(ExpenseManagementApp app) {
        this.app = app;
        setLayout(new BorderLayout(0, 16));
        setBackground(UIConstants.BG_MAIN);
        buildUI();
    }

    private void buildUI() {
        // Header
        JLabel title = UIConstants.createSectionTitle("\u25CE  Department Budget Overview");
        add(title, BorderLayout.NORTH);

        budgetCardsPanel = new JPanel();
        budgetCardsPanel.setLayout(new BoxLayout(budgetCardsPanel, BoxLayout.Y_AXIS));
        budgetCardsPanel.setOpaque(false);

        JScrollPane sp = new JScrollPane(budgetCardsPanel);
        sp.setBorder(null);
        sp.getViewport().setOpaque(false);
        sp.setOpaque(false);
        add(sp, BorderLayout.CENTER);

        refresh();
    }

    public void refresh() {
        budgetCardsPanel.removeAll();

        // Get IT department budget
        try {
            String info = app.getFacade().getDepartmentBudgetInfo("IT");

            if (info.startsWith("Department not found")) {
                JLabel notFound = new JLabel("No budget data available.");
                notFound.setFont(UIConstants.FONT_BODY);
                notFound.setForeground(UIConstants.TEXT_MUTED);
                budgetCardsPanel.add(notFound);
            } else {
                // Parse: "Dept: IT, Budget: 50000, Spent: 15000, Remaining: 35000"
                String[] parts = info.split(", ");
                String dept = "IT";
                BigDecimal budgetLimit = BigDecimal.ZERO;
                BigDecimal spent = BigDecimal.ZERO;
                BigDecimal remaining = BigDecimal.ZERO;

                for (String part : parts) {
                    if (part.contains("Budget:")) {
                        budgetLimit = new BigDecimal(part.split("Budget: ")[1].trim());
                    } else if (part.contains("Spent:")) {
                        spent = new BigDecimal(part.split("Spent: ")[1].trim());
                    } else if (part.contains("Remaining:")) {
                        remaining = new BigDecimal(part.split("Remaining: ")[1].trim());
                    }
                }

                budgetCardsPanel.add(createBudgetCard(dept, budgetLimit, spent, remaining));
            }
        } catch (Exception e) {
            JLabel errorLabel = new JLabel("Error loading budget: " + e.getMessage());
            errorLabel.setFont(UIConstants.FONT_BODY);
            errorLabel.setForeground(UIConstants.DANGER);
            budgetCardsPanel.add(errorLabel);
        }

        // Payroll status card
        budgetCardsPanel.add(Box.createVerticalStrut(16));
        budgetCardsPanel.add(createPayrollStatusCard());

        budgetCardsPanel.revalidate();
        budgetCardsPanel.repaint();
    }

    private JPanel createBudgetCard(String dept, BigDecimal limit, BigDecimal spent, BigDecimal remaining) {
        JPanel card = UIConstants.createCard();
        card.setLayout(new BorderLayout(0, 16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        // Title row
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);

        JLabel deptTitle = new JLabel("\uD83C\uDFE2  " + dept + " Department");
        deptTitle.setFont(UIConstants.FONT_SUBTITLE);
        deptTitle.setForeground(UIConstants.TEXT_PRIMARY);
        titleRow.add(deptTitle, BorderLayout.WEST);

        double utilPercent = limit.compareTo(BigDecimal.ZERO) > 0
            ? spent.divide(limit, 4, java.math.RoundingMode.HALF_UP).doubleValue() * 100 : 0;
        Color utilizationColor = utilPercent > 80 ? UIConstants.DANGER
            : (utilPercent > 60 ? UIConstants.WARNING : UIConstants.SUCCESS);

        JLabel percentLabel = new JLabel(String.format("%.1f%% utilized", utilPercent));
        percentLabel.setFont(UIConstants.FONT_BODY_BOLD);
        percentLabel.setForeground(utilizationColor);
        titleRow.add(percentLabel, BorderLayout.EAST);

        card.add(titleRow, BorderLayout.NORTH);

        // Center: Progress bar + stats
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        centerPanel.setOpaque(false);

        // Custom progress bar
        JPanel progressBar = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();
                int barH = 20;
                int y = (h - barH) / 2;

                // Background track
                g2.setColor(UIConstants.BG_MAIN);
                g2.fillRoundRect(0, y, w, barH, 10, 10);

                // Filled portion
                int fillW = (int) (w * (utilPercent / 100.0));
                g2.setColor(utilizationColor);
                g2.fillRoundRect(0, y, fillW, barH, 10, 10);

                g2.dispose();
            }
        };
        progressBar.setOpaque(false);
        progressBar.setPreferredSize(new Dimension(0, 32));
        progressBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        centerPanel.add(progressBar);
        centerPanel.add(Box.createVerticalStrut(16));

        // Stats grid
        JPanel statsGrid = new JPanel(new GridLayout(1, 3, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        statsGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        statsGrid.add(createMiniStat("Total Budget", "$" + limit.toPlainString(), UIConstants.PRIMARY));
        statsGrid.add(createMiniStat("Spent", "$" + spent.toPlainString(), UIConstants.DANGER));
        statsGrid.add(createMiniStat("Remaining", "$" + remaining.toPlainString(), UIConstants.SUCCESS));

        centerPanel.add(statsGrid);

        card.add(centerPanel, BorderLayout.CENTER);

        return card;
    }

    private JPanel createMiniStat(String label, String value, Color color) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel valLabel = new JLabel(value);
        valLabel.setFont(UIConstants.FONT_SUBTITLE);
        valLabel.setForeground(color);
        valLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(valLabel);

        JLabel nameLabel = new JLabel(label);
        nameLabel.setFont(UIConstants.FONT_SMALL);
        nameLabel.setForeground(UIConstants.TEXT_MUTED);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(nameLabel);

        return panel;
    }

    private JPanel createPayrollStatusCard() {
        JPanel card = UIConstants.createCard();
        card.setLayout(new BorderLayout(0, 12));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel title = new JLabel("\uD83D\uDCB3  Payroll Integration Status");
        title.setFont(UIConstants.FONT_SUBTITLE);
        title.setForeground(UIConstants.TEXT_PRIMARY);
        card.add(title, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);

        boolean available = false;
        try { available = app.getFacade().isPayrollAvailable(); } catch (Exception ignored) {}

        // Status row
        JPanel statusRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        statusRow.setOpaque(false);
        statusRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel statusIcon = new JLabel(available ? "\u2705" : "\u274C");
        statusIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 16));
        statusRow.add(statusIcon);

        JLabel statusText = new JLabel(available ? "Payroll system is ONLINE" : "Payroll system is OFFLINE");
        statusText.setFont(UIConstants.FONT_BODY_BOLD);
        statusText.setForeground(available ? UIConstants.SUCCESS : UIConstants.DANGER);
        statusRow.add(statusText);

        content.add(statusRow);
        content.add(Box.createVerticalStrut(12));

        // Approved claims for payroll
        try {
            var payrollClaims = app.getFacade().getApprovedClaimsForPayroll("2024-01-01", "2024-12-31");
            JLabel countLabel = new JLabel("Approved claims ready for payroll: " + payrollClaims.size());
            countLabel.setFont(UIConstants.FONT_BODY);
            countLabel.setForeground(UIConstants.TEXT_SECONDARY);
            countLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            content.add(countLabel);

            for (var pc : payrollClaims) {
                JLabel claimLabel = new JLabel(String.format(
                    "  \u2022  Employee: %s | Claim #%d | Amount: $%s",
                    pc.getEmployeeId(), pc.getClaimId(), pc.getApprovedAmount()
                ));
                claimLabel.setFont(UIConstants.FONT_SMALL);
                claimLabel.setForeground(UIConstants.TEXT_MUTED);
                claimLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
                content.add(claimLabel);
            }
        } catch (Exception e) {
            JLabel err = new JLabel("Error: " + e.getMessage());
            err.setFont(UIConstants.FONT_SMALL);
            err.setForeground(UIConstants.DANGER);
            content.add(err);
        }

        content.add(Box.createVerticalStrut(12));

        JLabel adapterNote = new JLabel("\u24D8  Approved claims are automatically synced with the payroll system for processing");
        adapterNote.setFont(UIConstants.FONT_SMALL);
        adapterNote.setForeground(UIConstants.INFO);
        adapterNote.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(adapterNote);

        card.add(content, BorderLayout.CENTER);
        return card;
    }
}
