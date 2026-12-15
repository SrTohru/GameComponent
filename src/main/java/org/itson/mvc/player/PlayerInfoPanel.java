package org.itson.mvc.player;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import org.itson.game.PlayerProfile;

/**
 * Tarjeta compacta de un jugador: avatar, nombre, contador de fichas/puntos e
 * insignia de turno o ganador.
 */
public class PlayerInfoPanel extends JPanel {

    private static final int CARD_ARC = 18;
    private static final Color GOLD = new Color(0xFFC107);
    private static final Color GOLD_LIGHT = new Color(0xFFE082);
    private static final Color GREEN = new Color(0x69F0AE);
    private static final Color TEXT_LIGHT = new Color(224, 228, 238);
    private static final Color BORDER_IDLE = new Color(255, 255, 255, 55);

    private final PlayerProfile profile;
    private final JLabel nameLabel;
    private final JLabel countLabel;
    private final JLabel badgeLabel;

    private int tileCount;
    private Integer points;
    private boolean activeTurn;
    private boolean winner;

    public PlayerInfoPanel(PlayerProfile profile) {
        this.profile = profile;
        setPreferredSize(new Dimension(204, 96));
        setMinimumSize(new Dimension(180, 90));
        setOpaque(false);
        setLayout(new BorderLayout(8, 0));
        setBorder(BorderFactory.createEmptyBorder(12, 10, 10, 10));

        String displayName = profile == null || profile.getName() == null || profile.getName().isBlank()
                ? "Jugador" : profile.getName();

        HudAvatar avatar = new HudAvatar(60, 14);
        avatar.setFallbackText(displayName);
        if (profile != null) {
            avatar.setResourcePath(profile.getAvatarResourcePath());
        }
        add(avatar, BorderLayout.WEST);

        nameLabel = new JLabel(displayName);
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        nameLabel.setToolTipText(displayName);

        countLabel = new JLabel();
        countLabel.setForeground(TEXT_LIGHT);
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        badgeLabel = new JLabel(" ");
        badgeLabel.setFont(new Font("SansSerif", Font.BOLD, 11));
        badgeLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JPanel texts = new JPanel(new GridLayout(3, 1, 0, 0));
        texts.setOpaque(false);
        texts.add(nameLabel);
        texts.add(countLabel);
        texts.add(badgeLabel);
        add(texts, BorderLayout.CENTER);

        updateCountLabel();
        updateBadge();
    }

    public PlayerProfile getProfile() {
        return profile;
    }

    /** Guarda el ultimo conteo de fichas y lo muestra si no hay puntos activos. */
    public void setTileCount(int count) {
        this.tileCount = Math.max(0, count);
        updateCountLabel();
        repaint();
    }

    /** Activa/desactiva el estado de turno (borde dorado + insignia TURNO). */
    public void setActiveTurn(boolean active) {
        this.activeTurn = active;
        updateBadge();
        repaint();
    }

    /** Muestra "Puntos: N" si points != null; si es null vuelve a "Fichas: N". */
    public void setPoints(Integer points) {
        this.points = points;
        updateCountLabel();
        repaint();
    }

    /** Muestra la insignia GANADOR y un borde destacado. */
    public void setWinner(boolean winner) {
        this.winner = winner;
        updateBadge();
        repaint();
    }

    private void updateCountLabel() {
        if (points == null) {
            countLabel.setText("Fichas: " + tileCount);
            countLabel.setForeground(TEXT_LIGHT);
        } else {
            countLabel.setText("Puntos: " + points);
            countLabel.setForeground(GOLD_LIGHT);
        }
    }

    private void updateBadge() {
        if (winner) {
            badgeLabel.setText("GANADOR");
            badgeLabel.setForeground(GREEN);
        } else if (activeTurn) {
            badgeLabel.setText("TURNO");
            badgeLabel.setForeground(GOLD);
        } else {
            badgeLabel.setText(" ");
            badgeLabel.setForeground(TEXT_LIGHT);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        RoundRectangle2D card = new RoundRectangle2D.Float(1.5f, 1.5f, w - 3f, h - 3f, CARD_ARC, CARD_ARC);
        g2.setPaint(new GradientPaint(0, 0, new Color(32, 36, 52, 224), 0, h,
                new Color(12, 14, 22, 218)));
        g2.fill(card);

        if (activeTurn || winner) {
            g2.setColor(winner ? new Color(105, 240, 174, 40) : new Color(255, 193, 7, 38));
            g2.fill(new RoundRectangle2D.Float(4.5f, 4.5f, w - 9f, h - 9f, CARD_ARC - 4, CARD_ARC - 4));
        }

        Color borderColor = winner ? GREEN : (activeTurn ? GOLD : BORDER_IDLE);
        float strokeWidth = (winner || activeTurn) ? 2.6f : 1f;
        g2.setColor(borderColor);
        g2.setStroke(new java.awt.BasicStroke(strokeWidth));
        g2.draw(card);
        g2.dispose();
    }
}
