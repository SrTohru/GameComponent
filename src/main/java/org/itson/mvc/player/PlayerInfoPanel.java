package org.itson.mvc.player;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import org.itson.game.PlayerProfile;

/**
 * Tarjeta de un jugador (esqueleto inicial; la feature player-hud la completa).
 */
public class PlayerInfoPanel extends JPanel {

    private final PlayerProfile profile;
    private final JLabel nameLabel;
    private final JLabel countLabel;
    private final JLabel badgeLabel;

    public PlayerInfoPanel(PlayerProfile profile) {
        this.profile = profile;
        setPreferredSize(new Dimension(204, 92));
        setLayout(new BorderLayout(6, 2));
        setBackground(new Color(24, 24, 24, 210));
        setOpaque(true);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 60), 1),
                BorderFactory.createEmptyBorder(4, 6, 4, 6)));

        JLabel avatarLabel = new JLabel();
        ImageIcon icon = profile == null ? null : ImagesSourcersIcon(profile);
        if (icon != null) {
            avatarLabel.setIcon(new ImageIcon(icon.getImage().getScaledInstance(64, 64, Image.SCALE_SMOOTH)));
        }
        add(avatarLabel, BorderLayout.WEST);

        nameLabel = new JLabel(profile == null ? "Jugador" : profile.getName());
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        countLabel = new JLabel("Fichas: 0");
        countLabel.setForeground(new Color(220, 220, 220));
        badgeLabel = new JLabel(" ");
        badgeLabel.setForeground(new Color(0xFFE082));
        badgeLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        badgeLabel.setHorizontalAlignment(SwingConstants.LEFT);

        JPanel texts = new JPanel(new GridLayout(3, 1));
        texts.setOpaque(false);
        texts.add(nameLabel);
        texts.add(countLabel);
        texts.add(badgeLabel);
        add(texts, BorderLayout.CENTER);
    }

    private static ImageIcon ImagesSourcersIcon(PlayerProfile profile) {
        return org.itson.enums.ImagesSourcers.loadIcon(profile.getAvatarResourcePath());
    }

    public PlayerProfile getProfile() {
        return profile;
    }

    public void setTileCount(int count) {
        countLabel.setText("Fichas: " + count);
    }

    public void setActiveTurn(boolean active) {
        badgeLabel.setText(active ? "TURNO" : " ");
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(active ? new Color(0xFFC107) : new Color(255, 255, 255, 60),
                        active ? 3 : 1),
                BorderFactory.createEmptyBorder(active ? 2 : 4, active ? 4 : 6, active ? 2 : 4, active ? 4 : 6)));
    }

    public void setPoints(Integer points) {
        if (points == null) {
            countLabel.setText("Fichas: 0");
        } else {
            countLabel.setText("Puntos: " + points);
        }
    }

    public void setWinner(boolean winner) {
        if (winner) {
            badgeLabel.setText("GANADOR");
        }
    }
}
