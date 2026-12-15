package org.itson.mvc.player;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.imageio.ImageIO;
import javax.swing.JComponent;
import org.itson.enums.ImagesSourcers;

/**
 * Avatar cuadrado con esquinas redondeadas y recorte circular/redondeado.
 * Si no hay imagen valida muestra un marcador con la inicial del jugador.
 */
final class HudAvatar extends JComponent {

    private final int size;
    private final int arc;
    private Image image;
    private String fallbackText = "";

    HudAvatar(int size, int arc) {
        this.size = size;
        this.arc = arc;
        setOpaque(false);
        Dimension preferred = new Dimension(size, size);
        setPreferredSize(preferred);
        setMinimumSize(preferred);
        setMaximumSize(preferred);
    }

    void setResourcePath(String resourcePath) {
        Image loaded = null;
        if (resourcePath != null) {
            try {
                loaded = ImagesSourcers.loadImage(resourcePath);
            } catch (RuntimeException ex) {
                loaded = null;
            }
        }
        setImage(loaded);
    }

    void setImage(Image image) {
        this.image = image;
        repaint();
    }

    void setFallbackText(String text) {
        if (text == null || text.isEmpty()) {
            this.fallbackText = "";
        } else {
            this.fallbackText = text.substring(0, 1).toUpperCase();
        }
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        Shape clip = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, arc, arc);
        if (image != null && image.getWidth(null) > 0 && image.getHeight(null) > 0) {
            g2.setClip(clip);
            double scale = Math.max(w / (double) image.getWidth(null), h / (double) image.getHeight(null));
            int dw = (int) Math.ceil(image.getWidth(null) * scale);
            int dh = (int) Math.ceil(image.getHeight(null) * scale);
            int dx = (w - dw) / 2;
            int dy = (h - dh) / 2;
            g2.drawImage(image, dx, dy, dw, dh, this);
            g2.setClip(null);
        } else {
            g2.setPaint(new GradientPaint(0, 0, new Color(58, 66, 88), w, h, new Color(26, 30, 42)));
            g2.fill(clip);
            if (!fallbackText.isEmpty()) {
                g2.setColor(new Color(235, 238, 245));
                g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(12, (int) (size * 0.42))));
                FontMetrics fm = g2.getFontMetrics();
                int tx = (w - fm.stringWidth(fallbackText)) / 2;
                int ty = (h - fm.getAscent() + fm.getDescent()) / 2;
                g2.drawString(fallbackText, tx, ty);
            }
        }

        g2.setColor(new Color(255, 255, 255, 95));
        g2.setStroke(new java.awt.BasicStroke(1.4f));
        g2.draw(clip);
        g2.dispose();
    }
}
