package mainPackage;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

public class UITheme {
    public static final Color NAVY = new Color(13, 38, 63);
    public static final Color BLUE = new Color(24, 95, 165);
    public static final Color BLUE_SOFT = new Color(232, 241, 252);
    public static final Color LIGHT_BG = new Color(246, 248, 252);
    public static final Color CARD_BG = Color.WHITE;
    public static final Color BORDER = new Color(220, 226, 235);
    public static final Color TEXT_DARK = new Color(20, 28, 38);
    public static final Color TEXT_MUTED = new Color(110, 118, 129);

    public static final Font TITLE = new Font("Arial", Font.BOLD, 24);
    public static final Font SECTION = new Font("Arial", Font.BOLD, 18);
    public static final Font BODY = new Font("Arial", Font.PLAIN, 13);
    public static final Font BUTTON = new Font("Arial", Font.BOLD, 18);
    public static final Font LABEL = new Font("Arial", Font.BOLD, 12);

    private static void styleButtonBase(JButton btn) {
        btn.setFont(BUTTON);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
    }

    public static void stylePrimaryButton(JButton btn) {
        styleButtonBase(btn);
        btn.setBackground(BLUE);
        btn.setForeground(Color.WHITE);
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
    }

    public static void styleSecondaryButton(JButton btn) {
        styleButtonBase(btn);
        btn.setBackground(BLUE_SOFT);
        btn.setForeground(BLUE);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(188, 210, 233)),
            new EmptyBorder(10, 18, 10, 18)
        ));
    }

    public static void styleGhostButton(JButton btn) {
        styleButtonBase(btn);
        btn.setBackground(Color.WHITE);
        btn.setForeground(TEXT_MUTED);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(10, 18, 10, 18)
        ));
    }

    public static void styleComboBox(JComboBox<?> box) {
        box.setFont(BODY);
        box.setBackground(Color.WHITE);
        box.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(4, 8, 4, 8)
        ));
    }

    public static void styleTextField(JTextField field) {
        field.setFont(BODY);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(8, 10, 8, 10)
        ));
    }

    public static void styleSpinner(JSpinner spinner) {
        spinner.setFont(BODY);
        JComponent editor = spinner.getEditor();
        if (editor instanceof JSpinner.DefaultEditor) {
            JTextField textField = ((JSpinner.DefaultEditor) editor).getTextField();
            styleTextField(textField);
        }
        spinner.setBorder(BorderFactory.createLineBorder(BORDER));
    }

    public static void styleRadioButton(JRadioButton button) {
        button.setFont(BODY);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setForeground(TEXT_DARK);
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(BODY);
        table.setForeground(TEXT_DARK);
        table.setSelectionBackground(BLUE);
        table.setSelectionForeground(Color.WHITE);
        JTableHeader header = table.getTableHeader();
        header.setFont(SECTION);
        header.setBackground(NAVY);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        table.setGridColor(BORDER);
    }

    public static void styleCardPanel(JPanel panel) {
        styleCardPanel(panel, 18);
    }

    public static void styleCardPanel(JPanel panel, int padding) {
        panel.setBackground(CARD_BG);
        Border b = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER),
            new EmptyBorder(padding, padding, padding, padding)
        );
        panel.setBorder(b);
    }

    public static void styleScrollPane(JScrollPane scrollPane) {
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER));
        scrollPane.getViewport().setBackground(CARD_BG);
    }
}
