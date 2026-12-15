package org.itson.mvc.Pool;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.itson.enums.ImagesSourcers;

/**
 * Vista del pozo (esqueleto inicial; la feature pool-panel la completa).
 */
public class PoolView extends JPanel {

    private final Image poolImage;
    private int remainingCount;
    private boolean drawEnabled;
    private Runnable onDrawListener;

    public PoolView() {
        setPreferredSize(new Dimension(150, 170));
        setOpaque(false);
        poolImage = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_POOL());
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (drawEnabled && SwingUtilities.isLeftMouseButton(e) && onDrawListener != null) {
                    onDrawListener.run();
                }
            }
        });
    }

    public void setRemainingCount(int count) {
        this.remainingCount = count;
        repaint();
    }

    public void setDrawEnabled(boolean enabled) {
        this.drawEnabled = enabled;
        setCursor(enabled ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
        repaint();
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
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (poolImage != null) {
            g2.drawImage(poolImage, 0, 0, 120, 130, this);
        } else {
            g2.setColor(new Color(60, 40, 20));
            g2.fillRoundRect(0, 0, 120, 130, 14, 14);
        }
        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        g2.drawString("Pozo: " + remainingCount, 8, 148);
        if (drawEnabled) {
            g2.setColor(new Color(76, 175, 80));
            g2.drawString("Comer ficha", 8, 166);
        }
        g2.dispose();
    }
}
