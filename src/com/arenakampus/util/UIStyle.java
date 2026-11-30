package com.arenakampus.util;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public final class UIStyle {

    public static final Color COLOR_PRIMARY = new Color(30, 58, 95);
    public static final Color COLOR_ACCENT = new Color(13, 148, 136);
    public static final Color COLOR_SURFACE = new Color(248, 250, 252);
    public static final Color BG_APP = COLOR_SURFACE;

    public static final Color COLOR_PRIMARY_DARK = new Color(20, 41, 69);
    public static final Color COLOR_PRIMARY_HOVER = new Color(41, 78, 125);
    public static final Color COLOR_CARD_BG = Color.WHITE;
    public static final Color COLOR_BORDER = new Color(203, 213, 225);
    public static final Color COLOR_TEXT_DARK = new Color(15, 23, 42);
    public static final Color COLOR_TEXT_MUTED = new Color(100, 116, 139);
    public static final Color COLOR_DANGER = new Color(220, 38, 38);

    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_HEADER = new Font(FONT_FAMILY, Font.BOLD, 22);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 18);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);

    private UIStyle() {
    }

    public static Image createAppIcon() {
        int size = 64;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        GradientPaint gp = new GradientPaint(0, 0, COLOR_PRIMARY, size, size, COLOR_ACCENT);
        g2.setPaint(gp);
        g2.fillRoundRect(2, 2, size - 4, size - 4, 16, 16);

        g2.setColor(new Color(255, 255, 255, 90));
        g2.drawRoundRect(3, 3, size - 6, size - 6, 14, 14);

        g2.setColor(Color.WHITE);
        Font iconFont = new Font(FONT_FAMILY, Font.BOLD, 26);
        g2.setFont(iconFont);
        FontMetrics fm = g2.getFontMetrics();
        String text = "AK";
        int x = (size - fm.stringWidth(text)) / 2;
        int y = ((size - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, x, y);

        g2.dispose();
        return img;
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, COLOR_ACCENT, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, COLOR_PRIMARY, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, COLOR_DANGER, Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return createPrimaryButton(text);
    }

    public static JButton createNeutralButton(String text) {
        return createStyledButton(text, COLOR_TEXT_MUTED, Color.WHITE);
    }

    public static JLabel createTitleLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADER);
        label.setForeground(COLOR_PRIMARY);
        return label;
    }

    public static JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SUBTITLE);
        label.setForeground(COLOR_TEXT_DARK);
        return label;
    }

    public static JTextField createTextField(int columns) {
        JTextField field = new JTextField(columns);
        styleTextField(field);
        return field;
    }

    private static JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BUTTON);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(COLOR_TEXT_DARK);
        field.setBackground(Color.WHITE);
        Border line = BorderFactory.createLineBorder(COLOR_BORDER, 1);
        Border padding = BorderFactory.createEmptyBorder(7, 10, 7, 10);
        field.setBorder(BorderFactory.createCompoundBorder(line, padding));
        field.setPreferredSize(new Dimension(260, 36));
    }

    public static JPanel createCardPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(COLOR_CARD_BG);
        Border line = BorderFactory.createLineBorder(COLOR_BORDER, 1);
        Border padding = BorderFactory.createEmptyBorder(20, 24, 20, 24);
        panel.setBorder(BorderFactory.createCompoundBorder(line, padding));
        return panel;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(28);
        table.setGridColor(COLOR_BORDER);
        table.setSelectionBackground(COLOR_ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.getTableHeader().setFont(FONT_SUBTITLE);
        table.getTableHeader().setBackground(COLOR_PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
    }

    public static void setPadding(JComponent comp, int top, int left, int bottom, int right) {
        comp.setBorder(BorderFactory.createEmptyBorder(top, left, bottom, right));
    }
}
