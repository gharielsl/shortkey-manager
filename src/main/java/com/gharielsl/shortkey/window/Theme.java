package com.gharielsl.shortkey.window;

import javax.swing.*;
import java.awt.*;

public class Theme {
    public static final Color BG = new Color(12, 12, 13);
    public static final Color SURFACE = new Color(18, 18, 20);
    public static final Color SURFACE2 = new Color(22, 22, 25);
    public static final Color SURFACE3 = new Color(28, 28, 32);
    public static final Color BORDER_COL = new Color(55, 55, 60);
    public static final Color ACCENT = new Color(97, 177, 121);
    public static final Color ACCENT_DIM = new Color(70, 130, 95);
    public static final Color TEXT_PRI = new Color(245, 245, 250);
    public static final Color TEXT_SEC = new Color(130, 135, 140);
    public static final Color DANGER = new Color(255, 110, 100);
    public static final Color DANGER_DIM = new Color(70, 30, 28);
    public static final Color SUCCESS = new Color(110, 200, 140);
    public static final Color WARN = new Color(255, 190, 90);
    public static final Color HOVER_BG = new Color(30, 30, 34);
    public static final Color SEL_BG = new Color(36, 60, 45);
    public static final Color TEXT_MATCH = new Color(140, 230, 170);
    public static final Color MATCH_BG = new Color(30, 55, 40);
    public static final Color HIDDEN_FG = new Color(160, 160, 175);
    public static final Color COPY_HOVER = new Color(45, 65, 55);


    public static final Font FONT_MONO = new Font("JetBrains Mono", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("JetBrains Mono", Font.BOLD, 13);
    public static final Font FONT_UI = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_UI_SM = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 11);
    public static final Font FONT_SEARCH = new Font("JetBrains Mono", Font.PLAIN, 15);
    public static final Font FONT_KEY = new Font("JetBrains Mono", Font.BOLD, 13);
    public static final Font FONT_VAL = new Font("JetBrains Mono", Font.PLAIN, 11);
    public static final Font FONT_HINT = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_COPYBTN = new Font("JetBrains Mono", Font.PLAIN, 10);

    public static JButton primaryButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? ACCENT : ACCENT_DIM);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_UI);
        b.setForeground(TEXT_PRI);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton cancelButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? SURFACE3 : SURFACE2);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_UI);
        b.setForeground(TEXT_PRI);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton dangerButton(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? new Color(120, 35, 30) : DANGER_DIM);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(FONT_UI);
        b.setForeground(TEXT_PRI);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
