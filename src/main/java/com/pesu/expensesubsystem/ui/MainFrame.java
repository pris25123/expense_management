package com.pesu.expensesubsystem.ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Main application window with sidebar navigation and card-based content area.
 */
public class MainFrame extends JFrame {

    private final JPanel contentArea;
    private final CardLayout cardLayout;
    private final ExpenseManagementApp app;
    private JPanel sidebarPanel;
    private JLabel currentUserLabel;
    private JLabel currentRoleLabel;
    private String activeNav = "dashboard";

    // Panel references
    private DashboardPanel dashboardPanel;
    private SubmitClaimPanel submitClaimPanel;
    private MyClaimsPanel myClaimsPanel;
    private ApprovalPanel approvalPanel;
    private BudgetPanel budgetPanel;
    private AuditPanel auditPanel;

    public MainFrame(ExpenseManagementApp app) {
        this.app = app;
        this.cardLayout = new CardLayout();
        this.contentArea = new JPanel(cardLayout);
        this.contentArea.setBackground(UIConstants.BG_MAIN);

        setTitle("Expense Management System — PESU");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 750));
        setLocationRelativeTo(null);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UIConstants.BG_MAIN);

        // Sidebar
        sidebarPanel = createSidebar();
        root.add(sidebarPanel, BorderLayout.WEST);

        // Content wrapper with padding
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.setBackground(UIConstants.BG_MAIN);
        contentWrapper.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Top bar
        contentWrapper.add(createTopBar(), BorderLayout.NORTH);

        // Main content
        initPanels();
        contentWrapper.add(contentArea, BorderLayout.CENTER);

        root.add(contentWrapper, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void initPanels() {
        dashboardPanel = new DashboardPanel(app);
        submitClaimPanel = new SubmitClaimPanel(app, this);
        myClaimsPanel = new MyClaimsPanel(app);
        approvalPanel = new ApprovalPanel(app);
        budgetPanel = new BudgetPanel(app);
        auditPanel = new AuditPanel(app);

        contentArea.add(dashboardPanel, "dashboard");
        contentArea.add(submitClaimPanel, "submit");
        contentArea.add(myClaimsPanel, "myclaims");
        contentArea.add(approvalPanel, "approvals");
        contentArea.add(budgetPanel, "budget");
        contentArea.add(auditPanel, "audit");
    }

    // ── Sidebar ────────────────────────────────────────────────────

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UIConstants.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 0));
        sidebar.setBorder(new EmptyBorder(0, 0, 0, 0));

        // Logo / Brand area
        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setBackground(UIConstants.SIDEBAR_BG);
        brandPanel.setBorder(new EmptyBorder(24, 20, 24, 20));
        brandPanel.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 80));

        JLabel logo = new JLabel("\u2B21 ExpenseMS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        brandPanel.add(logo, BorderLayout.CENTER);
        sidebar.add(brandPanel);

        // Divider
        sidebar.add(createDivider());

        // Nav section label
        sidebar.add(createNavSectionLabel("MAIN MENU"));

        // Nav items
        sidebar.add(createNavItem("dashboard",  "\u25A3  Dashboard",   true));
        sidebar.add(createNavItem("submit",     "\u271A  Submit Claim", true));
        sidebar.add(createNavItem("myclaims",   "\u2630  My Claims",    true));

        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavSectionLabel("MANAGEMENT"));

        sidebar.add(createNavItem("approvals",  "\u2714  Approvals",    true));
        sidebar.add(createNavItem("budget",     "\u25CE  Budget",       true));

        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(createNavSectionLabel("SYSTEM"));

        sidebar.add(createNavItem("audit",      "\u2637  Audit Log",    true));

        // Push user info to bottom
        sidebar.add(Box.createVerticalGlue());

        // Divider
        sidebar.add(createDivider());

        // Current user info
        JPanel userPanel = new JPanel(new BorderLayout(10, 0));
        userPanel.setBackground(UIConstants.SIDEBAR_BG);
        userPanel.setBorder(new EmptyBorder(12, 20, 16, 20));
        userPanel.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 70));

        JPanel userInfo = new JPanel();
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setBackground(UIConstants.SIDEBAR_BG);

        currentUserLabel = new JLabel("Not logged in");
        currentUserLabel.setFont(UIConstants.FONT_BODY_BOLD);
        currentUserLabel.setForeground(Color.WHITE);

        currentRoleLabel = new JLabel("—");
        currentRoleLabel.setFont(UIConstants.FONT_SMALL);
        currentRoleLabel.setForeground(UIConstants.SIDEBAR_TEXT);

        userInfo.add(currentUserLabel);
        userInfo.add(Box.createVerticalStrut(2));
        userInfo.add(currentRoleLabel);

        userPanel.add(userInfo, BorderLayout.CENTER);
        sidebar.add(userPanel);

        return sidebar;
    }

    private JPanel createNavItem(String key, String text, boolean enabled) {
        JPanel item = new JPanel(new BorderLayout());
        item.setBackground(key.equals(activeNav) ? UIConstants.SIDEBAR_HOVER : UIConstants.SIDEBAR_BG);
        item.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 44));
        item.setBorder(new EmptyBorder(0, 20, 0, 20));
        item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel label = new JLabel(text);
        label.setFont(UIConstants.FONT_SIDEBAR);
        label.setForeground(key.equals(activeNav) ? Color.WHITE : UIConstants.SIDEBAR_TEXT);
        item.add(label, BorderLayout.CENTER);

        if (key.equals(activeNav)) {
            JPanel indicator = new JPanel();
            indicator.setPreferredSize(new Dimension(3, 0));
            indicator.setBackground(UIConstants.PRIMARY);
            item.add(indicator, BorderLayout.WEST);
        }

        item.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                navigateTo(key);
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                if (!key.equals(activeNav)) {
                    item.setBackground(UIConstants.SIDEBAR_HOVER);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (!key.equals(activeNav)) {
                    item.setBackground(UIConstants.SIDEBAR_BG);
                }
            }
        });

        return item;
    }

    private JPanel createNavSectionLabel(String text) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UIConstants.SIDEBAR_BG);
        panel.setBorder(new EmptyBorder(12, 20, 6, 20));
        panel.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 36));

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lbl.setForeground(UIConstants.TEXT_MUTED);
        panel.add(lbl, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDivider() {
        JPanel div = new JPanel();
        div.setBackground(UIConstants.SIDEBAR_HOVER);
        div.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 1));
        div.setPreferredSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 1));
        return div;
    }

    // ── Top Bar ────────────────────────────────────────────────────

    private JPanel createTopBar() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UIConstants.BG_MAIN);
        topBar.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(UIConstants.FONT_TITLE);
        pageTitle.setForeground(UIConstants.TEXT_PRIMARY);
        topBar.add(pageTitle, BorderLayout.WEST);

        // Switchable user combo
        JPanel userSwitchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        userSwitchPanel.setBackground(UIConstants.BG_MAIN);

        JLabel switchLabel = new JLabel("Switch User:");
        switchLabel.setFont(UIConstants.FONT_BODY);
        switchLabel.setForeground(UIConstants.TEXT_SECONDARY);
        userSwitchPanel.add(switchLabel);

        String[] users = {"EMP001 — John Doe (Employee)", "MGR001 — Alice Manager (Manager)", "HR001 — Carol HR (HR)"};
        JComboBox<String> userCombo = UIConstants.createComboBox(users);
        userCombo.setPreferredSize(new Dimension(280, UIConstants.INPUT_HEIGHT));
        userCombo.addActionListener(e -> {
            int sel = userCombo.getSelectedIndex();
            switch (sel) {
                case 0: app.setCurrentUser("EMP001"); break;
                case 1: app.setCurrentUser("MGR001"); break;
                case 2: app.setCurrentUser("HR001");  break;
            }
            updateUserDisplay();
            refreshAllPanels();
        });
        userSwitchPanel.add(userCombo);
        topBar.add(userSwitchPanel, BorderLayout.EAST);

        return topBar;
    }

    // ── Navigation ─────────────────────────────────────────────────

    public void navigateTo(String key) {
        activeNav = key;
        cardLayout.show(contentArea, key);
        refreshCurrentPanel();

        // Rebuild sidebar highlight
        sidebarPanel.removeAll();
        initSidebarContent();
        sidebarPanel.revalidate();
        sidebarPanel.repaint();
    }

    private void initSidebarContent() {
        // Rebuild the sidebar items to reflect new active state
        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setBackground(UIConstants.SIDEBAR_BG);
        brandPanel.setBorder(new EmptyBorder(24, 20, 24, 20));
        brandPanel.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 80));
        JLabel logo = new JLabel("\u2B21 ExpenseMS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        brandPanel.add(logo, BorderLayout.CENTER);
        sidebarPanel.add(brandPanel);

        sidebarPanel.add(createDivider());
        sidebarPanel.add(createNavSectionLabel("MAIN MENU"));
        sidebarPanel.add(createNavItem("dashboard", "\u25A3  Dashboard", true));
        sidebarPanel.add(createNavItem("submit",    "\u271A  Submit Claim", true));
        sidebarPanel.add(createNavItem("myclaims",  "\u2630  My Claims", true));
        sidebarPanel.add(Box.createVerticalStrut(8));
        sidebarPanel.add(createNavSectionLabel("MANAGEMENT"));
        sidebarPanel.add(createNavItem("approvals", "\u2714  Approvals", true));
        sidebarPanel.add(createNavItem("budget",    "\u25CE  Budget", true));
        sidebarPanel.add(Box.createVerticalStrut(8));
        sidebarPanel.add(createNavSectionLabel("SYSTEM"));
        sidebarPanel.add(createNavItem("audit",     "\u2637  Audit Log", true));
        sidebarPanel.add(Box.createVerticalGlue());
        sidebarPanel.add(createDivider());

        // User info
        JPanel userPanel = new JPanel(new BorderLayout(10, 0));
        userPanel.setBackground(UIConstants.SIDEBAR_BG);
        userPanel.setBorder(new EmptyBorder(12, 20, 16, 20));
        userPanel.setMaximumSize(new Dimension(UIConstants.SIDEBAR_WIDTH, 70));
        JPanel userInfo = new JPanel();
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setBackground(UIConstants.SIDEBAR_BG);
        currentUserLabel = new JLabel(app.getCurrentUserName());
        currentUserLabel.setFont(UIConstants.FONT_BODY_BOLD);
        currentUserLabel.setForeground(Color.WHITE);
        currentRoleLabel = new JLabel(app.getCurrentUserRole());
        currentRoleLabel.setFont(UIConstants.FONT_SMALL);
        currentRoleLabel.setForeground(UIConstants.SIDEBAR_TEXT);
        userInfo.add(currentUserLabel);
        userInfo.add(Box.createVerticalStrut(2));
        userInfo.add(currentRoleLabel);
        userPanel.add(userInfo, BorderLayout.CENTER);
        sidebarPanel.add(userPanel);
    }

    // ── Refresh ────────────────────────────────────────────────────

    public void updateUserDisplay() {
        if (currentUserLabel != null) {
            currentUserLabel.setText(app.getCurrentUserName());
            currentRoleLabel.setText(app.getCurrentUserRole());
        }
    }

    public void refreshAllPanels() {
        dashboardPanel.refresh();
        submitClaimPanel.refresh();
        myClaimsPanel.refresh();
        approvalPanel.refresh();
        budgetPanel.refresh();
        auditPanel.refresh();
    }

    public void refreshCurrentPanel() {
        switch (activeNav) {
            case "dashboard": dashboardPanel.refresh(); break;
            case "submit":    submitClaimPanel.refresh(); break;
            case "myclaims":  myClaimsPanel.refresh();  break;
            case "approvals": approvalPanel.refresh();  break;
            case "budget":    budgetPanel.refresh();    break;
            case "audit":     auditPanel.refresh();     break;
        }
    }
}
