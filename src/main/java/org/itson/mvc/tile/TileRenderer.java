package org.itson.mvc.tile;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import org.itson.domaincomponent.domain.Tile;

/**
 * Dibuja fichas de domino (boca arriba o boca abajo) en cualquier tamano.
 */
public final class TileRenderer {

    private static final double[][][] PIP_PATTERNS = {
        {},
        {{1, 1}},
        {{0, 0}, {2, 2}},
        {{0, 0}, {1, 1}, {2, 2}},
        {{0, 0}, {2, 0}, {0, 2}, {2, 2}},
        {{0, 0}, {2, 0}, {1, 1}, {0, 2}, {2, 2}},
        {{0, 0}, {2, 0}, {0, 1}, {2, 1}, {0, 2}, {2, 2}}
    };

    private TileRenderer() {
    }

    public static void paintTile(Graphics2D g, Rectangle bounds, Tile tile, boolean vertical,
            boolean faceDown, boolean selected, boolean playable) {
        if (tile == null) {
            return;
        }
        paintTile(g, bounds, tile.getFirstFace().getValue(), tile.getSecondFace().getValue(),
                vertical, faceDown, selected, playable);
    }

    public static void paintTile(Graphics2D g, Rectangle bounds, int firstValue, int secondValue,
            boolean vertical, boolean faceDown, boolean selected, boolean playable) {
        if (g == null || bounds == null || bounds.width <= 2 || bounds.height <= 2) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int x = bounds.x;
        int y = bounds.y;
        int w = bounds.width;
        int h = bounds.height;
        int arc = Math.max(4, Math.min(w, h) / 6);
        RoundRectangle2D shape = new RoundRectangle2D.Float(x, y, w, h, arc, arc);

        if (playable) {
            g2.setColor(new Color(76, 175, 80, 170));
            g2.setStroke(new BasicStroke(Math.max(3f, Math.min(w, h) / 12f)));
            g2.draw(new RoundRectangle2D.Float(x - 2, y - 2, w + 4, h + 4, arc + 3, arc + 3));
        }

        if (faceDown) {
            g2.setPaint(new GradientPaint(x, y, new Color(0x8B1E1E), x + w, y + h, new Color(0x4A0E0E)));
            g2.fill(shape);
            g2.setColor(new Color(0xF5F5F5));
            g2.setStroke(new BasicStroke(Math.max(1.2f, Math.min(w, h) / 24f)));
            g2.draw(shape);

            float inset = Math.max(3f, Math.min(w, h) / 9f);
            g2.setColor(new Color(255, 255, 255, 150));
            g2.setStroke(new BasicStroke(1f));
            g2.draw(new RoundRectangle2D.Float(x + inset, y + inset, w - 2 * inset, h - 2 * inset,
                    Math.max(2, arc - 3), Math.max(2, arc - 3)));

            double cx = x + w / 2.0;
            double cy = y + h / 2.0;
            double r = Math.max(2.0, Math.min(w, h) / 7.0);
            Path2D diamond = new Path2D.Double();
            diamond.moveTo(cx, cy - r);
            diamond.lineTo(cx + r, cy);
            diamond.lineTo(cx, cy + r);
            diamond.lineTo(cx - r, cy);
            diamond.closePath();
            g2.setColor(new Color(255, 255, 255, 190));
            g2.fill(diamond);
            g2.dispose();
            return;
        }

        g2.setPaint(new GradientPaint(x, y, new Color(0xFFFDF4), x, y + h, new Color(0xEFE6CF)));
        g2.fill(shape);
        g2.setColor(new Color(0x5B4636));
        g2.setStroke(new BasicStroke(Math.max(1.2f, Math.min(w, h) / 26f)));
        g2.draw(shape);

        Color pipColor = new Color(0x1E1E1E);
        g2.setColor(new Color(0x8A7A66));
        g2.setStroke(new BasicStroke(1.2f));
        if (vertical) {
            int midY = y + h / 2;
            int pad = Math.max(4, w / 5);
            g2.drawLine(x + pad, midY, x + w - pad, midY);
            paintPips(g2, new Rectangle(x + 2, y + 2, w - 4, h / 2 - 4), firstValue, pipColor);
            paintPips(g2, new Rectangle(x + 2, y + h / 2 + 2, w - 4, h - h / 2 - 4), secondValue, pipColor);
        } else {
            int midX = x + w / 2;
            int pad = Math.max(4, h / 5);
            g2.drawLine(midX, y + pad, midX, y + h - pad);
            paintPips(g2, new Rectangle(x + 2, y + 2, w / 2 - 4, h - 4), firstValue, pipColor);
            paintPips(g2, new Rectangle(x + w / 2 + 2, y + 2, w - w / 2 - 4, h - 4), secondValue, pipColor);
        }

        if (selected) {
            g2.setColor(new Color(0xFFC107));
            g2.setStroke(new BasicStroke(Math.max(2.5f, Math.min(w, h) / 14f)));
            g2.draw(new RoundRectangle2D.Float(x - 1, y - 1, w + 2, h + 2, arc + 2, arc + 2));
        }
        g2.dispose();
    }

    private static void paintPips(Graphics2D g2, Rectangle area, int value, Color color) {
        if (value <= 0 || area.width <= 2 || area.height <= 2) {
            return;
        }
        double r = Math.max(1.6, Math.min(area.width, area.height) / 9.5);
        double[][] points = PIP_PATTERNS[Math.min(value, 6)];
        g2.setColor(color);
        for (double[] p : points) {
            double cx = area.x + area.width * (0.23 + 0.27 * p[0]);
            double cy = area.y + area.height * (0.23 + 0.27 * p[1]);
            g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        }
    }
}
