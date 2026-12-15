package org.itson.mvc.Pool;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.itson.enums.ImagesSourcers;

/**
 * Panel del pozo: muestra la imagen del pozo, el contador de fichas restantes
 * y la accion "Comer ficha" cuando esta habilitado.
 */
public class PoolView extends JPanel {

    private static final Dimension PREFERRED_SIZE = new Dimension(160, 200);
    private static final int OUTER_MARGIN = 6;
    private static final int INNER_PADDING = 11;
    private static final int BADGE_HEIGHT = 26;
    private static final int BADGE_BOTTOM_GAP = 10;
    private static final int FRAME_TOP = 10;
    private static final int FRAME_ARC = 14;
    private static final int PANEL_ARC = 20;

    private static final Color ACCENT = new Color(76, 220, 120);
    private static final Color ACCENT_DARK_TEXT = new Color(10, 42, 20);
    private static final Color PANEL_BG = new Color(18, 18, 24, 215);
    private static final Color TEXT_PRIMARY = Color.WHITE;
    private static final Color TEXT_DIM = new Color(232, 232, 236, 140);
    private static final Color TEXT_DISABLED_0 = new Color(232, 232, 236, 170);
    private static final Color FALLBACK_TOP = new Color(74, 48, 28);
    private static final Color FALLBACK_BOTTOM = new Color(30, 20, 12);

    private static BufferedImage sourcePoolImage;
    private static boolean sourcePoolImageLoaded;

    private int remainingCount;
    private boolean drawEnabled;
    private Runnable onDrawListener;

    private BufferedImage scaledPoolImage;
    private int scaledWidth;
    private int scaledHeight;

    public PoolView() {
        setPreferredSize(PREFERRED_SIZE);
        setMinimumSize(new Dimension(120, 160));
        setOpaque(false);
        setCursor(Cursor.getDefaultCursor());
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!drawEnabled || onDrawListener == null) {
                    return;
                }
                if (SwingUtilities.isLeftMouseButton(e)) {
                    onDrawListener.run();
                }
            }
        });
    }

    public void setRemainingCount(int count) {
        int normalized = Math.max(0, count);
        if (this.remainingCount != normalized) {
            this.remainingCount = normalized;
        }
        repaint();
    }

    public int getRemainingCount() {
        return remainingCount;
    }

    public void setDrawEnabled(boolean enabled) {
        this.drawEnabled = enabled;
        setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
    }

    public boolean isDrawEnabled() {
        return drawEnabled;
    }

    public void setOnDrawListener(Runnable listener) {
        this.onDrawListener = listener;
    }

    public void refresh() {
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            paintPool(g2);
        } finally {
            g2.dispose();
        }
    }

    private void paintPool(Graphics2D g2) {
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        int bgX = OUTER_MARGIN;
        int bgY = OUTER_MARGIN;
        int bgW = w - 2 * OUTER_MARGIN;
        int bgH = h - 2 * OUTER_MARGIN;
        if (bgW < 40 || bgH < 60) {
            bgX = 0;
            bgY = 0;
            bgW = w;
            bgH = h;
        }
        RoundRectangle2D bgShape = new RoundRectangle2D.Double(bgX, bgY, bgW, bgH, PANEL_ARC, PANEL_ARC);

        if (drawEnabled) {
            paintGlow(g2, bgShape);
        }

        g2.setColor(PANEL_BG);
        g2.fill(bgShape);

        int frameX = bgX + INNER_PADDING;
        int frameW = Math.max(10, bgW - 2 * INNER_PADDING);
        int badgeW = Math.max(40, Math.min(frameW, 126));
        int badgeH = BADGE_HEIGHT;
        int badgeX = bgX + (bgW - badgeW) / 2;
        int badgeY = bgY + bgH - BADGE_BOTTOM_GAP - badgeH;

        String labelText = remainingCount == 0
                ? "Pozo vacío"
                : "Pozo: " + remainingCount + (remainingCount == 1 ? " ficha" : " fichas");
        Font labelFont = fitFont(g2, labelText, Font.BOLD, 16f, frameW + 4);
        FontMetrics labelFm = g2.getFontMetrics(labelFont);
        int labelBaseline = badgeY - 10;
        int frameY = bgY + FRAME_TOP;
        int frameH = Math.max(12, labelBaseline - labelFm.getAscent() - 7 - frameY);
        RoundRectangle2D frameShape = new RoundRectangle2D.Double(frameX, frameY, frameW, frameH, FRAME_ARC, FRAME_ARC);

        // Imagen del pozo dentro de un marco redondeado.
        Shape oldClip = g2.getClip();
        g2.clip(frameShape);
        BufferedImage image = getPoolSourceImage();
        if (image != null) {
            paintCoverImage(g2, image, frameX, frameY, frameW, frameH);
        } else {
            paintFallbackImage(g2, frameX, frameY, frameW, frameH);
        }
        if (!drawEnabled) {
            g2.setColor(new Color(8, 8, 12, 118));
            g2.fillRect(frameX, frameY, frameW, frameH);
        }
        g2.setClip(oldClip);

        if (drawEnabled) {
            g2.setColor(new Color(76, 220, 120, 55));
            g2.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(frameShape);
        }
        g2.setStroke(new BasicStroke(drawEnabled ? 2.4f : 1.5f));
        g2.setColor(drawEnabled ? ACCENT : new Color(255, 255, 255, 65));
        g2.draw(frameShape);

        // Insignia circular con el numero de fichas sobre la esquina de la imagen.
        int chipRadius = 15;
        int chipCx = frameX + frameW - 17;
        int chipCy = frameY + 17;
        if (chipCx - chipRadius < frameX + 2) {
            chipCx = frameX + chipRadius + 2;
        }
        if (chipCy - chipRadius < frameY + 2) {
            chipCy = frameY + chipRadius + 2;
        }
        g2.setColor(new Color(14, 16, 20, 235));
        g2.fillOval(chipCx - chipRadius, chipCy - chipRadius, chipRadius * 2, chipRadius * 2);
        g2.setStroke(new BasicStroke(2f));
        g2.setColor(drawEnabled ? ACCENT : new Color(255, 255, 255, 95));
        g2.drawOval(chipCx - chipRadius, chipCy - chipRadius, chipRadius * 2, chipRadius * 2);
        Font chipFont = new Font("SansSerif", Font.BOLD, remainingCount > 9 ? 14 : 15);
        FontMetrics chipFm = g2.getFontMetrics(chipFont);
        int chipBaseline = chipCy + (chipFm.getAscent() - chipFm.getDescent()) / 2;
        drawCenteredText(g2, String.valueOf(remainingCount), chipCx, chipBaseline, chipFont,
                drawEnabled ? Color.WHITE : new Color(255, 255, 255, 150));

        // Contador grande y claro debajo de la imagen.
        Color labelColor;
        if (!drawEnabled) {
            labelColor = remainingCount == 0 ? TEXT_DISABLED_0 : TEXT_DIM;
        } else {
            labelColor = remainingCount == 0 ? new Color(255, 255, 255, 170) : TEXT_PRIMARY;
        }
        drawCenteredText(g2, labelText, bgX + bgW / 2, labelBaseline, labelFont, labelColor);

        // Insignia "COMER FICHA" / estado atenuado.
        RoundRectangle2D badgeShape = new RoundRectangle2D.Double(badgeX, badgeY, badgeW, badgeH, badgeH, badgeH);
        if (drawEnabled) {
            g2.setColor(new Color(76, 220, 120, 45));
            g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(badgeShape);
            g2.setColor(ACCENT);
            g2.fill(badgeShape);
            g2.setPaint(new GradientPaint(0f, badgeY, new Color(255, 255, 255, 70),
                    0f, badgeY + badgeH, new Color(255, 255, 255, 0)));
            g2.fill(badgeShape);
        } else {
            g2.setColor(new Color(255, 255, 255, 18));
            g2.fill(badgeShape);
            g2.setColor(new Color(255, 255, 255, 55));
            g2.setStroke(new BasicStroke(1.2f));
            g2.draw(badgeShape);
        }
        String badgeText = "COMER FICHA";
        Font badgeFont = fitFont(g2, badgeText, Font.BOLD, 11.5f, badgeW - 14);
        FontMetrics badgeFm = g2.getFontMetrics(badgeFont);
        int badgeBaseline = badgeY + (badgeH - badgeFm.getHeight()) / 2 + badgeFm.getAscent();
        drawCenteredText(g2, badgeText, badgeX + badgeW / 2, badgeBaseline, badgeFont,
                drawEnabled ? ACCENT_DARK_TEXT : new Color(255, 255, 255, 90));

        // Borde del panel.
        g2.setStroke(new BasicStroke(drawEnabled ? 2.2f : 1.4f));
        g2.setColor(drawEnabled ? ACCENT : new Color(255, 255, 255, 55));
        g2.draw(bgShape);
    }

    private static void paintGlow(Graphics2D g2, RoundRectangle2D shape) {
        g2.setColor(new Color(76, 220, 120, 34));
        g2.setStroke(new BasicStroke(11f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(shape);
        g2.setColor(new Color(76, 220, 120, 80));
        g2.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(shape);
    }

    private void paintCoverImage(Graphics2D g2, BufferedImage image, int frameX, int frameY, int frameW, int frameH) {
        double scale = Math.max(frameW / (double) image.getWidth(), frameH / (double) image.getHeight());
        int targetW = Math.max(frameW, (int) Math.ceil(image.getWidth() * scale));
        int targetH = Math.max(frameH, (int) Math.ceil(image.getHeight() * scale));
        BufferedImage scaled = getScaledImage(image, targetW, targetH);
        int dx = frameX + (frameW - targetW) / 2;
        int dy = frameY + (frameH - targetH) / 2;
        g2.drawImage(scaled, dx, dy, null);
    }

    private BufferedImage getScaledImage(BufferedImage source, int targetW, int targetH) {
        if (scaledPoolImage != null && scaledWidth == targetW && scaledHeight == targetH) {
            return scaledPoolImage;
        }
        BufferedImage scaled = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D sg = scaled.createGraphics();
        try {
            sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            sg.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            sg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            sg.setComposite(AlphaComposite.Src);
            sg.drawImage(source, 0, 0, targetW, targetH, null);
        } finally {
            sg.dispose();
        }
        scaledPoolImage = scaled;
        scaledWidth = targetW;
        scaledHeight = targetH;
        return scaled;
    }

    private static void paintFallbackImage(Graphics2D g2, int x, int y, int w, int h) {
        g2.setPaint(new GradientPaint(x, y, FALLBACK_TOP, x, y + h, FALLBACK_BOTTOM));
        g2.fillRect(x, y, w, h);

        int tileW = Math.max(18, Math.min(42, w / 3));
        int tileH = Math.max(26, Math.min(62, (int) (tileW * 1.45)));
        int cx = x + w / 2;
        int cy = y + h / 2;
        int[] offsets = {-tileW / 2 - 4, 0, tileW / 2 + 4};
        int[] lift = {4, 0, 4};
        for (int i = 0; i < offsets.length; i++) {
            int tx = cx + offsets[i] - tileW / 2;
            int ty = cy + lift[i] - tileH / 2;
            g2.setColor(new Color(24, 34, 58));
            g2.fillRoundRect(tx, ty, tileW, tileH, 7, 7);
            g2.setColor(new Color(226, 218, 198));
            g2.setStroke(new BasicStroke(1.6f));
            g2.drawRoundRect(tx, ty, tileW, tileH, 7, 7);
            g2.drawLine(tx + 4, ty + tileH / 2, tx + tileW - 4, ty + tileH / 2);
            int pip = Math.max(2, tileW / 8);
            g2.setColor(new Color(226, 218, 198, 190));
            g2.fillOval(cx + offsets[i] - pip / 2, ty + tileH / 4 - pip / 2, pip, pip);
            g2.fillOval(cx + offsets[i] - pip / 2, ty + (tileH * 3) / 4 - pip / 2, pip, pip);
        }
    }

    private static Font fitFont(Graphics2D g2, String text, int style, float maxSize, int maxWidth) {
        float size = maxSize;
        Font font = new Font("SansSerif", style, 12).deriveFont(size);
        FontMetrics fm = g2.getFontMetrics(font);
        while (size > 9f && fm.stringWidth(text) > maxWidth) {
            size -= 0.5f;
            font = font.deriveFont(size);
            fm = g2.getFontMetrics(font);
        }
        return font;
    }

    private static void drawCenteredText(Graphics2D g2, String text, int centerX, int baselineY,
            Font font, Color color) {
        g2.setFont(font);
        g2.setColor(color);
        FontMetrics fm = g2.getFontMetrics();
        int tx = centerX - fm.stringWidth(text) / 2;
        g2.drawString(text, tx, baselineY);
    }

    private static synchronized BufferedImage getPoolSourceImage() {
        if (!sourcePoolImageLoaded) {
            sourcePoolImageLoaded = true;
            BufferedImage loaded = null;
            try {
                loaded = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_POOL());
            } catch (RuntimeException ex) {
                loaded = null;
            }
            sourcePoolImage = loaded;
        }
        return sourcePoolImage;
    }
}
