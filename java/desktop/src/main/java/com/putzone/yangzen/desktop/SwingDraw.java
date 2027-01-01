package com.putzone.yangzen.desktop;

import com.putzone.yangzen.core.Draw;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Implementação de Draw com Java2D (Graphics2D), a biblioteca de
 * desenho que já vem com o Java — sem dependências externas.
 */
public class SwingDraw implements Draw {
    private final Graphics2D g;

    public SwingDraw(Graphics2D g) {
        this.g = g;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    }

    private void color(int argb) {
        g.setColor(new Color(argb, true));
    }

    @Override public void rect(float x, float y, float w, float h, int color) {
        color(color);
        g.fillRect(Math.round(x), Math.round(y), Math.round(w), Math.round(h));
    }

    @Override public void roundRect(float x, float y, float w, float h, float radius, int color) {
        color(color);
        g.fillRoundRect(Math.round(x), Math.round(y), Math.round(w), Math.round(h),
                Math.round(radius * 2), Math.round(radius * 2));
    }

    @Override public void oval(float x, float y, float w, float h, int color) {
        color(color);
        g.fillOval(Math.round(x), Math.round(y), Math.round(w), Math.round(h));
    }

    @Override public void circle(float cx, float cy, float r, int color) {
        oval(cx - r, cy - r, r * 2, r * 2, color);
    }

    @Override public void line(float x1, float y1, float x2, float y2, float thickness, int color) {
        color(color);
        g.setStroke(new BasicStroke(thickness, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.drawLine(Math.round(x1), Math.round(y1), Math.round(x2), Math.round(y2));
    }

    @Override public void triangle(float x1, float y1, float x2, float y2,
                                   float x3, float y3, int color) {
        color(color);
        g.fillPolygon(
                new int[]{Math.round(x1), Math.round(x2), Math.round(x3)},
                new int[]{Math.round(y1), Math.round(y2), Math.round(y3)}, 3);
    }

    @Override public void text(String s, float x, float y, float size, int color,
                               boolean bold, int align) {
        color(color);
        g.setFont(new Font(Font.SANS_SERIF, bold ? Font.BOLD : Font.PLAIN, Math.round(size)));
        FontMetrics fm = g.getFontMetrics();
        float tx = switch (align) {
            case 1 -> x - fm.stringWidth(s) / 2f;
            case 2 -> x - fm.stringWidth(s);
            default -> x;
        };
        g.drawString(s, tx, y);
    }

    @Override public void verticalGradient(float x, float y, float w, float h,
                                           int topColor, int bottomColor) {
        g.setPaint(new GradientPaint(x, y, new Color(topColor, true),
                x, y + h, new Color(bottomColor, true)));
        g.fillRect(Math.round(x), Math.round(y), Math.round(w), Math.round(h));
    }

    private java.awt.geom.AffineTransform savedTransform;

    @Override public void save() { savedTransform = g.getTransform(); }
    @Override public void restore() { if (savedTransform != null) g.setTransform(savedTransform); }
    @Override public void translate(float x, float y) { g.translate(x, y); }
}
