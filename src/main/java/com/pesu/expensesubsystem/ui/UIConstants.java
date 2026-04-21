package com.pesu.expensesubsystem.ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/**
 * Centralized styling constants for a modern, premium Swing UI.
 */
public class UIConstants {

    // ── Color Palette ──────────────────────────────────────────────
    public static final Color PRIMARY       = new Color(37, 99, 235);    // #2563EB
    public static final Color PRIMARY_DARK  = new Color(29, 78, 216);    // #1D4ED8
    public static final Color PRIMARY_LIGHT = new Color(219, 234, 254);  // #DBEAFE

    public static final Color SIDEBAR_BG    = new Color(15, 23, 42);     // #0F172A
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);     // #1E293B
    public static final Color SIDEBAR_TEXT  = new Color(203, 213, 225);  // #CBD5E1

    public static final Color BG_MAIN       = new Color(241, 245, 249);  // #F1F5F9
    public static final Color BG_CARD       = Color.WHITE;
    public static final Color BG_INPUT      = new Color(248, 250, 252);  // #F8FAFC

    public static final Color TEXT_PRIMARY   = new Color(30, 41, 59);    // #1E293B
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139); // #64748B
    public static final Color TEXT_MUTED     = new Color(148, 163, 184); // #94A3B8

    public static final Color SUCCESS        = new Color(16, 185, 129);  // #10B981
    public static final Color SUCCESS_LIGHT  = new Color(209, 250, 229); // #D1FAE5
    public static final Color WARNING        = new Color(245, 158, 11);  // #F59E0B
    public static final Color WARNING_LIGHT  = new Color(254, 243, 199); // #FEF3C7
    public static final Color DANGER         = new Color(239, 68, 68);   // #EF4444
    public static final Color DANGER_LIGHT   = new Color(254, 226, 226); // #FEE2E2
    public static final Color INFO           = new Color(59, 130, 246);  // #3B82F6
    public static final Color INFO_LIGHT     = new Color(219, 234, 254); // #DBEAFE

    public static final Color BORDER         = new Color(226, 232, 240); // #E2E8F0
    public static final Color DIVIDER        = new Color(241, 245, 249); // #F1F5F9

    // ── Fonts ──────────────────────────────────────────────────────
    public static final Font FONT_TITLE       = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SUBTITLE    = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_HEADING     = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_BODY        = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL       = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_SIDEBAR     = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_BUTTON      = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TABLE_HEADER= new Font("Segoe UI", Font.BOLD, 12);

    // ── Dimensions ─────────────────────────────────────────────────
    public static final int SIDEBAR_WIDTH  = 240;
    public static final int CARD_PADDING   = 20;
    public static final int CARD_RADIUS    = 12;
    public static final int BUTTON_HEIGHT  = 38;
    public static final int INPUT_HEIGHT   = 36;

    // ── Factory Methods ────────────────────────────────────────────

    /** Styled primary button */
    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setForeground(Color.WHITE);
        btn.setBackground(PRIMARY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setPreferredSize(new Dimension(btn.getPreferredSize().width + 30, BUTTON_HEIGHT));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(PRIMARY_DARK); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(PRIMARY); }
        });
        return btn;
    }

    /** Styled success button */
    public static JButton createSuccessButton(String text) {
        JButton btn = createPrimaryButton(text);
        btn.setBackground(SUCCESS);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(SUCCESS.darker()); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(SUCCESS); }
        });
        return btn;
    }

    /** Styled danger button */
    public static JButton createDangerButton(String text) {
        JButton btn = createPrimaryButton(text);
        btn.setBackground(DANGER);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(DANGER.darker()); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(DANGER); }
        });
        return btn;
    }

    /** Styled text field */
    public static JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(BG_INPUT);
        field.setBorder(new CompoundBorder(
            new LineBorder(BORDER, 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
        field.setPreferredSize(new Dimension(250, INPUT_HEIGHT));
        field.setToolTipText(placeholder);
        return field;
    }

    /** Styled combo box */
    public static <T> JComboBox<T> createComboBox(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setBackground(BG_INPUT);
        combo.setForeground(TEXT_PRIMARY);
        combo.setPreferredSize(new Dimension(250, INPUT_HEIGHT));
        return combo;
    }

    /** Card panel with shadow effect */
    public static JPanel createCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Shadow
                g2.setColor(new Color(0, 0, 0, 15));
                g2.fillRoundRect(2, 2, getWidth() - 2, getHeight() - 2, CARD_RADIUS, CARD_RADIUS);
                // Card
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 3, CARD_RADIUS, CARD_RADIUS);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(CARD_PADDING, CARD_PADDING, CARD_PADDING, CARD_PADDING));
        return card;
    }

    /** Section title label */
    public static JLabel createSectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SUBTITLE);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    /** Form label */
    public static JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BODY_BOLD);
        lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    /** Status badge */
    public static JLabel createStatusBadge(String status) {
        JLabel badge = new JLabel(status, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setOpaque(false);
        badge.setFont(FONT_SMALL);
        badge.setBorder(new EmptyBorder(3, 10, 3, 10));

        switch (status.toUpperCase()) {
            case "APPROVED":
                badge.setForeground(new Color(6, 95, 70));
                badge.setBackground(SUCCESS_LIGHT);
                break;
            case "REJECTED":
                badge.setForeground(new Color(153, 27, 27));
                badge.setBackground(DANGER_LIGHT);
                break;
            case "PENDING":
                badge.setForeground(new Color(146, 64, 14));
                badge.setBackground(WARNING_LIGHT);
                break;
            default:
                badge.setForeground(new Color(30, 64, 175));
                badge.setBackground(INFO_LIGHT);
                break;
        }
        return badge;
    }

    /** Apply modern table styling */
    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setRowHeight(40);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(DIVIDER);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setBorder(null);

        // Style header
        table.getTableHeader().setFont(FONT_TABLE_HEADER);
        table.getTableHeader().setForeground(TEXT_SECONDARY);
        table.getTableHeader().setBackground(BG_MAIN);
        table.getTableHeader().setBorder(new CompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, BORDER),
            new EmptyBorder(8, 12, 8, 12)
        ));
        table.getTableHeader().setReorderingAllowed(false);
    }

    /** Styled scroll pane (hide scrollbar borders) */
    public static JScrollPane createStyledScrollPane(Component view) {
        JScrollPane sp = new JScrollPane(view);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getViewport().setBackground(BG_CARD);
        return sp;
    }
}
