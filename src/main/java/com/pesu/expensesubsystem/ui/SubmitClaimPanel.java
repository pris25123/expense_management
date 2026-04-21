package com.pesu.expensesubsystem.ui;

import com.pesu.expensesubsystem.dto.SubmitClaimRequest;
import com.pesu.expensesubsystem.dto.SubmitClaimResponse;
import com.pesu.expensesubsystem.entity.Receipt;
import com.pesu.expensesubsystem.enums.CategoryType;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel for submitting a new expense claim with receipt file upload.
 */
public class SubmitClaimPanel extends JPanel {

    private final ExpenseManagementApp app;
    private final MainFrame mainFrame;

    private JTextField amountField;
    private JTextField dateField;
    private JTextField descriptionField;
    private JComboBox<String> categoryCombo;
    private JPanel resultPanel;
    private JLabel userLabel;

    // Receipt upload
    private final List<File> attachedFiles = new ArrayList<>();
    private JPanel fileListPanel;
    private JLabel fileCountLabel;

    public SubmitClaimPanel(ExpenseManagementApp app, MainFrame mainFrame) {
        this.app = app;
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout(0, 20));
        setBackground(UIConstants.BG_MAIN);
        buildUI();
    }

    private void buildUI() {
        // Title
        JLabel title = UIConstants.createSectionTitle("\u271A  Submit New Expense Claim");
        add(title, BorderLayout.NORTH);

        // Scrollable content
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setOpaque(false);

        // ─── Form Card ───
        JPanel card = UIConstants.createCard();
        card.setLayout(new BorderLayout(0, 16));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 500));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        // Row 0: Category
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formGrid.add(UIConstants.createFormLabel("Category *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        String[] categories = {"TRAVEL \u2014 Flight, train, taxi, fuel",
                               "FOOD \u2014 Meals, groceries, restaurants",
                               "ACCOMMODATION \u2014 Hotels, lodging",
                               "OTHER \u2014 Miscellaneous expenses"};
        categoryCombo = UIConstants.createComboBox(categories);
        categoryCombo.setPreferredSize(new Dimension(400, UIConstants.INPUT_HEIGHT));
        formGrid.add(categoryCombo, gbc);

        // Row 1: Amount
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formGrid.add(UIConstants.createFormLabel("Amount ($) *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        amountField = UIConstants.createTextField("Enter amount (e.g. 500.00)");
        amountField.setPreferredSize(new Dimension(400, UIConstants.INPUT_HEIGHT));
        formGrid.add(amountField, gbc);

        // Row 2: Expense Date
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formGrid.add(UIConstants.createFormLabel("Expense Date *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        dateField = UIConstants.createTextField("YYYY-MM-DD");
        dateField.setText(LocalDate.now().toString());
        dateField.setPreferredSize(new Dimension(400, UIConstants.INPUT_HEIGHT));
        formGrid.add(dateField, gbc);

        // Row 3: Description
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formGrid.add(UIConstants.createFormLabel("Description *"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        descriptionField = UIConstants.createTextField("Brief description of expense");
        descriptionField.setPreferredSize(new Dimension(400, UIConstants.INPUT_HEIGHT));
        formGrid.add(descriptionField, gbc);

        // Row 4: Receipt Upload
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formGrid.add(UIConstants.createFormLabel("Receipts"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        JPanel uploadRow = new JPanel(new BorderLayout(8, 0));
        uploadRow.setOpaque(false);

        JButton attachBtn = UIConstants.createPrimaryButton("\uD83D\uDCCE  Attach Receipt");
        attachBtn.setPreferredSize(new Dimension(170, UIConstants.BUTTON_HEIGHT));
        attachBtn.addActionListener(e -> handleAttachFile());
        uploadRow.add(attachBtn, BorderLayout.WEST);

        fileCountLabel = new JLabel("No files attached");
        fileCountLabel.setFont(UIConstants.FONT_SMALL);
        fileCountLabel.setForeground(UIConstants.TEXT_MUTED);
        uploadRow.add(fileCountLabel, BorderLayout.CENTER);

        formGrid.add(uploadRow, gbc);

        // Row 5: File list area
        gbc.gridx = 1; gbc.gridy = 5; gbc.weightx = 1;
        fileListPanel = new JPanel();
        fileListPanel.setLayout(new BoxLayout(fileListPanel, BoxLayout.Y_AXIS));
        fileListPanel.setOpaque(false);
        formGrid.add(fileListPanel, gbc);

        // Row 6: Submitting as
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0;
        formGrid.add(UIConstants.createFormLabel("Submitting As"), gbc);
        gbc.gridx = 1; gbc.weightx = 1;
        userLabel = new JLabel();
        userLabel.setFont(UIConstants.FONT_BODY);
        userLabel.setForeground(UIConstants.PRIMARY);
        userLabel.setText(app.getCurrentUserId() + " \u2014 " + app.getCurrentUserName());
        formGrid.add(userLabel, gbc);

        // Row 7: Buttons
        gbc.gridx = 1; gbc.gridy = 7; gbc.weightx = 1;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnPanel.setOpaque(false);

        JButton submitBtn = UIConstants.createPrimaryButton("\u2714  Submit Claim");
        submitBtn.setPreferredSize(new Dimension(180, UIConstants.BUTTON_HEIGHT));
        submitBtn.addActionListener(e -> handleSubmit());
        btnPanel.add(submitBtn);

        JButton clearBtn = UIConstants.createDangerButton("\u2716  Clear");
        clearBtn.setPreferredSize(new Dimension(120, UIConstants.BUTTON_HEIGHT));
        clearBtn.addActionListener(e -> clearForm());
        btnPanel.add(clearBtn);

        formGrid.add(btnPanel, gbc);

        card.add(formGrid, BorderLayout.CENTER);
        contentPanel.add(card);

        // Result area
        resultPanel = new JPanel(new BorderLayout());
        resultPanel.setOpaque(false);
        resultPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        resultPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        resultPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(resultPanel);

        contentPanel.add(Box.createVerticalStrut(10));

        // ─── Submission Guidelines ───
        JPanel infoCard = UIConstants.createCard();
        infoCard.setLayout(new BorderLayout(0, 8));
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        infoCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel infoTitle = new JLabel("\u24D8  Submission Guidelines");
        infoTitle.setFont(UIConstants.FONT_BODY_BOLD);
        infoTitle.setForeground(UIConstants.INFO);
        infoCard.add(infoTitle, BorderLayout.NORTH);

        JTextArea infoText = new JTextArea(
            "1. All fields marked with * are required\n" +
            "2. Travel claims require prior authorization from your manager/HR\n" +
            "3. Claims are subject to department budget availability\n" +
            "4. Attach receipts in PDF, JPG, or PNG format (max 10 MB each)\n" +
            "5. Submitted claims will be reviewed by your department manager/HR"
        );
        infoText.setFont(UIConstants.FONT_SMALL);
        infoText.setForeground(UIConstants.TEXT_SECONDARY);
        infoText.setBackground(UIConstants.INFO_LIGHT);
        infoText.setEditable(false);
        infoText.setBorder(new EmptyBorder(8, 12, 8, 12));
        infoText.setOpaque(true);
        infoCard.add(infoText, BorderLayout.CENTER);

        contentPanel.add(infoCard);

        JScrollPane scrollPane = new JScrollPane(contentPanel);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);
    }

    // ── Receipt Upload ─────────────────────────────────────────────

    private void handleAttachFile() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Select Receipt File(s)");
        fileChooser.setMultiSelectionEnabled(true);

        // Allow common receipt file types
        fileChooser.setFileFilter(new FileNameExtensionFilter(
            "Receipt files (PDF, JPG, PNG, JPEG)", "pdf", "jpg", "png", "jpeg"
        ));
        fileChooser.addChoosableFileFilter(new FileNameExtensionFilter(
            "PDF Documents", "pdf"
        ));
        fileChooser.addChoosableFileFilter(new FileNameExtensionFilter(
            "Image Files", "jpg", "jpeg", "png", "gif", "bmp"
        ));
        fileChooser.setAcceptAllFileFilterUsed(true);

        int result = fileChooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File[] selectedFiles = fileChooser.getSelectedFiles();
            for (File file : selectedFiles) {
                if (!attachedFiles.contains(file)) {
                    attachedFiles.add(file);
                }
            }
            refreshFileList();
        }
    }

    private void refreshFileList() {
        fileListPanel.removeAll();

        if (attachedFiles.isEmpty()) {
            fileCountLabel.setText("No files attached");
            fileCountLabel.setForeground(UIConstants.TEXT_MUTED);
        } else {
            fileCountLabel.setText(attachedFiles.size() + " file(s) attached");
            fileCountLabel.setForeground(UIConstants.SUCCESS);
        }

        for (int i = 0; i < attachedFiles.size(); i++) {
            File file = attachedFiles.get(i);
            final int index = i;

            JPanel fileRow = new JPanel(new BorderLayout(8, 0));
            fileRow.setOpaque(false);
            fileRow.setBorder(new EmptyBorder(3, 0, 3, 0));
            fileRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));

            // File icon + name
            JPanel fileInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            fileInfo.setOpaque(false);

            String ext = getFileExtension(file.getName()).toUpperCase();
            JLabel fileIcon = new JLabel(getFileIcon(ext));
            fileIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
            fileInfo.add(fileIcon);

            JLabel nameLabel = new JLabel(file.getName());
            nameLabel.setFont(UIConstants.FONT_BODY);
            nameLabel.setForeground(UIConstants.TEXT_PRIMARY);
            fileInfo.add(nameLabel);

            JLabel sizeLabel = new JLabel("(" + formatFileSize(file.length()) + ")");
            sizeLabel.setFont(UIConstants.FONT_SMALL);
            sizeLabel.setForeground(UIConstants.TEXT_MUTED);
            fileInfo.add(sizeLabel);

            fileRow.add(fileInfo, BorderLayout.CENTER);

            // Remove button
            JButton removeBtn = new JButton("\u2716");
            removeBtn.setFont(UIConstants.FONT_SMALL);
            removeBtn.setForeground(UIConstants.DANGER);
            removeBtn.setBackground(UIConstants.DANGER_LIGHT);
            removeBtn.setBorderPainted(false);
            removeBtn.setFocusPainted(false);
            removeBtn.setPreferredSize(new Dimension(28, 24));
            removeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            removeBtn.setToolTipText("Remove this file");
            removeBtn.addActionListener(e -> {
                attachedFiles.remove(index);
                refreshFileList();
            });
            fileRow.add(removeBtn, BorderLayout.EAST);

            fileListPanel.add(fileRow);
        }

        fileListPanel.revalidate();
        fileListPanel.repaint();
    }

    // ── Claim Submission ───────────────────────────────────────────

    private void handleSubmit() {
        resultPanel.removeAll();

        // Validate inputs
        String amountText = amountField.getText().trim();
        String dateText = dateField.getText().trim();
        String description = descriptionField.getText().trim();

        if (amountText.isEmpty() || dateText.isEmpty() || description.isEmpty()) {
            showResult(false, "All fields are required.");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showResult(false, "Amount must be greater than zero.");
                return;
            }
        } catch (NumberFormatException e) {
            showResult(false, "Invalid amount format. Use numbers (e.g. 500.00).");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText);
        } catch (DateTimeParseException e) {
            showResult(false, "Invalid date format. Use YYYY-MM-DD.");
            return;
        }

        CategoryType category;
        int catIdx = categoryCombo.getSelectedIndex();
        switch (catIdx) {
            case 0: category = CategoryType.TRAVEL; break;
            case 1: category = CategoryType.FOOD; break;
            case 2: category = CategoryType.ACCOMMODATION; break;
            default: category = CategoryType.OTHER; break;
        }

        // Submit via facade
        try {
            SubmitClaimRequest request = new SubmitClaimRequest(
                app.getCurrentUserId(), amount, date, description, category
            );
            SubmitClaimResponse response = app.getFacade().submitClaim(request);

            if (response.isSuccess()) {
                // Save receipts linked to the claim
                int receiptCount = 0;
                for (File file : attachedFiles) {
                    try {
                        Receipt receipt = new Receipt(
                            response.getClaimId(),
                            file.getAbsolutePath(),
                            file.getName()
                        );
                        // Receipt ID is set by repository; using claimId as a placeholder
                        receipt.setReceiptId(System.currentTimeMillis() + receiptCount);
                        app.getReceiptRepository().save(receipt);
                        receiptCount++;
                    } catch (Exception ex) {
                        // Log but don't fail the claim
                        System.err.println("Failed to save receipt: " + ex.getMessage());
                    }
                }

                String receiptMsg = receiptCount > 0
                    ? "\nReceipts attached: " + receiptCount + " file(s)"
                    : "\nNo receipts attached";

                showResult(true,
                    "Claim submitted successfully!\n" +
                    "Claim ID: " + response.getClaimId() + "\n" +
                    "Status: " + response.getStatus() + "\n" +
                    "Message: " + response.getMessage() +
                    receiptMsg
                );
                clearForm();
                mainFrame.refreshAllPanels();
            } else {
                showResult(false, "Submission failed: " + response.getMessage());
            }
        } catch (Exception e) {
            showResult(false, "Error: " + e.getMessage());
        }
    }

    // ── UI Helpers ─────────────────────────────────────────────────

    private void showResult(boolean success, String message) {
        resultPanel.removeAll();

        JPanel msgPanel = new JPanel(new BorderLayout());
        msgPanel.setBackground(success ? UIConstants.SUCCESS_LIGHT : UIConstants.DANGER_LIGHT);
        msgPanel.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel icon = new JLabel(success ? "\u2705" : "\u274C");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        icon.setBorder(new EmptyBorder(0, 0, 0, 10));
        msgPanel.add(icon, BorderLayout.WEST);

        JTextArea msgText = new JTextArea(message);
        msgText.setFont(UIConstants.FONT_BODY);
        msgText.setForeground(success ? new Color(6, 95, 70) : new Color(153, 27, 27));
        msgText.setOpaque(false);
        msgText.setEditable(false);
        msgText.setLineWrap(true);
        msgText.setWrapStyleWord(true);
        msgPanel.add(msgText, BorderLayout.CENTER);

        resultPanel.add(msgPanel, BorderLayout.NORTH);
        resultPanel.revalidate();
        resultPanel.repaint();
    }

    public void refresh() {
        userLabel.setText(app.getCurrentUserId() + " \u2014 " + app.getCurrentUserName());
    }

    private void clearForm() {
        amountField.setText("");
        dateField.setText(LocalDate.now().toString());
        descriptionField.setText("");
        categoryCombo.setSelectedIndex(3); // OTHER
        attachedFiles.clear();
        refreshFileList();
    }

    private String getFileExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return (dot > 0) ? filename.substring(dot + 1) : "";
    }

    private String getFileIcon(String ext) {
        switch (ext.toLowerCase()) {
            case "pdf":  return "\uD83D\uDCC4";  // page facing up
            case "jpg":
            case "jpeg":
            case "png":
            case "gif":
            case "bmp":  return "\uD83D\uDDBC";  // framed picture
            default:     return "\uD83D\uDCCE";  // paperclip
        }
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }
}
