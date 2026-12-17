package br.com.entregaja.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Cursor;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;

public final class Theme {
    public static final Color NAVY = new Color(0x16, 0x3A, 0x5F);
    public static final Color TEAL = new Color(0x0B, 0x6F, 0x69);
    public static final Color AMBER = new Color(0xA6, 0x53, 0x00);
    public static final Color BACKGROUND = new Color(0xF3, 0xF6, 0xF9);
    public static final Color SURFACE = Color.WHITE;
    public static final Color TEXT = new Color(0x17, 0x2B, 0x3A);
    public static final Color MUTED = new Color(0x50, 0x62, 0x73);
    public static final Color BORDER = new Color(0xD8, 0xE1, 0xE8);
    public static final Color SUCCESS = new Color(0x17, 0x6B, 0x45);
    public static final Color DANGER = new Color(0x9B, 0x26, 0x38);
    public static final Font BODY = new Font("Arial", Font.PLAIN, 14);
    public static final Font LABEL = new Font("Arial", Font.BOLD, 13);
    public static final Font SECTION = new Font("Arial", Font.BOLD, 20);
    public static final Font TITLE = new Font("Arial", Font.BOLD, 25);

    private Theme() { }

    public static void applyDefaults() {
        UIManager.put("Label.font", BODY);
        UIManager.put("Button.font", LABEL);
        UIManager.put("TextField.font", BODY);
        UIManager.put("ComboBox.font", BODY);
        UIManager.put("Table.font", BODY);
        UIManager.put("TableHeader.font", LABEL);
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", LABEL);
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text, new ActionIcon(iconFor(text), java.awt.Color.WHITE));
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setForeground(java.awt.Color.WHITE);
        button.setBackground(NAVY);
        button.setIconTextGap(10);
        button.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        button.setHorizontalTextPosition(javax.swing.SwingConstants.RIGHT);
        button.setVerticalTextPosition(javax.swing.SwingConstants.CENTER);
        button.setFocusPainted(true);
        button.setRolloverEnabled(true);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(10, 18, 10, 18));
        Insets buttonPadding = new Insets(9, 16, 9, 16);
        setStableButtonBorder(button, NAVY, buttonPadding);
        button.setMinimumSize(new java.awt.Dimension(164, 46));
        button.setPreferredSize(new java.awt.Dimension(Math.max(164, button.getPreferredSize().width + 26), 46));
        button.setToolTipText(text);
        accessible(button, text, "Ação principal: " + text);
        installButtonStates(button, NAVY, new Color(0x20, 0x50, 0x78), new Color(0x0B, 0x6F, 0x69), true, buttonPadding);
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(NAVY);
        button.setBackground(java.awt.Color.WHITE);
        button.setFocusPainted(true);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMargin(new Insets(9, 14, 9, 14));
        Insets buttonPadding = new Insets(8, 13, 8, 13);
        setStableButtonBorder(button, BORDER, buttonPadding);
        java.awt.Dimension preferred = button.getPreferredSize();
        button.setMinimumSize(new java.awt.Dimension(preferred.width, 42));
        button.setPreferredSize(new java.awt.Dimension(preferred.width, 42));
        button.setToolTipText(text);
        accessible(button, text, "Ação secundária: " + text);
        installButtonStates(button, java.awt.Color.WHITE, new Color(0xE8, 0xF0, 0xF7), new Color(0xD8, 0xE8, 0xF2), false, buttonPadding);
        return button;
    }

    private static String iconFor(String text) {
        String normalized = text == null ? "" : text.toLowerCase(Locale.ROOT);
        if (normalized.contains("entrar") || normalized.contains("acessar")) return "login";
        if (normalized.contains("pedido")) return "order-add";
        if (normalized.contains("cliente")) return "person-add";
        if (normalized.contains("produto")) return "box-add";
        if (normalized.contains("entregador")) return "truck-add";
        return "add";
    }

    private static void setStableButtonBorder(JButton button, Color borderColor, Insets padding) {
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(borderColor, 2, true),
                new EmptyBorder(padding.top, padding.left, padding.bottom, padding.right)));
    }

    private static void installButtonStates(JButton button, Color normal, Color hover, Color pressed,
            boolean primary, Insets padding) {
        Color normalBorder = primary ? NAVY : BORDER;
        Color focusBorder = TEAL;
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hover);
                    setStableButtonBorder(button, button.isFocusOwner() ? focusBorder : normalBorder, padding);
                }
            }
            @Override public void mouseExited(MouseEvent e) {
                button.setBackground(normal);
                setStableButtonBorder(button, button.isFocusOwner() ? focusBorder : normalBorder, padding);
            }
            @Override public void mousePressed(MouseEvent e) {
                if (button.isEnabled()) button.setBackground(pressed);
            }
            @Override public void mouseReleased(MouseEvent e) {
                if (button.isEnabled() && button.getModel().isRollover()) button.setBackground(hover);
                else button.setBackground(normal);
                setStableButtonBorder(button, button.isFocusOwner() ? focusBorder : normalBorder, padding);
            }
        });
        button.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                setStableButtonBorder(button, focusBorder, padding);
            }
            @Override public void focusLost(FocusEvent e) {
                setStableButtonBorder(button, normalBorder, padding);
            }
        });
    }

    public static void configureField(JTextField field, String accessibleName) {
        field.setFont(BODY);
        field.setForeground(TEXT);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true), new EmptyBorder(8, 10, 8, 10)));
        field.setColumns(18);
        field.setToolTipText(accessibleName);
        accessible(field, accessibleName, "Campo de texto: " + accessibleName);
    }

    public static void accessible(JComponent component, String name, String description) {
        component.getAccessibleContext().setAccessibleName(name);
        component.getAccessibleContext().setAccessibleDescription(description);
    }

    public static javax.swing.JPanel card() {
        javax.swing.JPanel panel = new javax.swing.JPanel();
        panel.setBackground(SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true), new EmptyBorder(16, 16, 16, 16)));
        return panel;
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY);
        table.setRowHeight(38);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xEA, 0xEF, 0xF3));
        table.setSelectionBackground(new Color(0xE2, 0xEC, 0xF5));
        table.setSelectionForeground(TEXT);
        table.setAutoCreateRowSorter(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(new Color(0xF7, 0xF9, 0xFB));
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setFont(LABEL);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        accessible(table, "Tabela de registros", "Tabela de dados; use as setas do teclado para navegar entre as linhas.");
    }

    public static DefaultTableCellRenderer leftRenderer() {
        return new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                    boolean focused, int row, int column) {
                Component component = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 8));
                return component;
            }
        };
    }

    public static String money(java.math.BigDecimal value) {
        return NumberFormat.getCurrencyInstance(new Locale("pt", "BR")).format(value == null ? java.math.BigDecimal.ZERO : value);
    }

    public static String digits(String value) { return value == null ? "" : value.replaceAll("\\D", ""); }
}
