package com.gharielsl.shortkey.window;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.BaseMultiResolutionImage;

public class AppIcon {
    public static Image buildTrayIcon(int width, int height) {
        int scale = 3;
        int w = width * scale;
        int h = height * scale;

        BufferedImage highRes = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = highRes.createGraphics();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_COLOR_RENDERING, RenderingHints.VALUE_COLOR_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

        float strokeWidth = Math.max(1f, w * 0.08f);
        float halfStroke = strokeWidth / 2f;

        g2.setColor(Theme.ACCENT_DIM);
        g2.fillOval(Math.round(halfStroke), Math.round(halfStroke),
                Math.round(w - strokeWidth), Math.round(h - strokeWidth));

        g2.setStroke(new BasicStroke(strokeWidth));
        g2.setColor(Theme.ACCENT);
        g2.drawOval(Math.round(halfStroke), Math.round(halfStroke),
                Math.round(w - strokeWidth), Math.round(h - strokeWidth));

        int fontSize = (int)(w * 0.6);
        g2.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        FontMetrics fm = g2.getFontMetrics();
        String label = "K";

        int x = Math.round((w - fm.stringWidth(label)) / 2f);
        int y = Math.round((h - fm.getHeight()) / 2f + fm.getAscent() - halfStroke / 2f);

        g2.setColor(Theme.ACCENT);
        g2.drawString(label, x, y);

        g2.dispose();

        BufferedImage trayImg = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D gFinal = trayImg.createGraphics();
        gFinal.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        gFinal.drawImage(highRes, 0, 0, width, height, null);
        gFinal.dispose();

        return new BaseMultiResolutionImage(trayImg, highRes);
    }
}