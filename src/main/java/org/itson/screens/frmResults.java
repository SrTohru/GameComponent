package org.itson.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import org.itson.enums.ImagesSourcers;
import org.itson.mvc.Match.MatchResultData;

/**
 * Vista (diálogo modal) de resultados de la partida. Recibe únicamente datos
 * ya calculados y callbacks para revancha/salir; no consulta el dominio.
 */
public class frmResults extends JDialog {

    private static final int WIDTH = 840;
    private static final int HEIGHT = 650;
    private static final Color GOLD = new Color(255, 215, 90);
    private static final Color GOLD_BORDER = new Color(212, 175, 55);

    private final MatchResultData data;
    private final Runnable onRematch;
    private final Runnable onExit;

    public frmResults(JFrame owner, MatchResultData data, Runnable onRematch, Runnable onExit) {
        super(owner, "Resultados", true);
        if (data == null) {
            throw new IllegalArgumentException("Se requieren los datos de resultados de la partida.");
        }
        this.data = data;
        this.onRematch = onRematch;
        this.onExit = onExit;

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setResizable(false);

        boolean blocked = data.isBlocked();
        List<String> winnerNames = data.getWinnerNames();

        ResultPanel content = new ResultPanel();
        content.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        content.setLayout(null);
        setContentPane(content);

        TrophyPanel trophy = new TrophyPanel();
        trophy.setBounds((WIDTH - 104) / 2, 14, 104, 92);
        content.add(trophy);

        JLabel titleLabel = new JLabel(blocked ? "¡TRANCA!" : "¡DOMINÓ!", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 36));
        titleLabel.setForeground(GOLD);
        titleLabel.setBounds(40, 108, WIDTH - 80, 46);
        content.add(titleLabel);

        String winnersText;
        if (winnerNames.isEmpty()) {
            winnersText = "Sin ganador";
        } else if (winnerNames.size() == 1) {
            winnersText = "Gana " + winnerNames.get(0);
        } else {
            winnersText = "Ganan " + joinNames(winnerNames);
        }
        JLabel winnersLabel = new JLabel(winnersText, SwingConstants.CENTER);
        winnersLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        winnersLabel.setForeground(Color.WHITE);
        winnersLabel.setBounds(40, 152, WIDTH - 80, 32);
        content.add(winnersLabel);

        JLabel subtitleLabel = new JLabel(
                blocked ? "La partida terminó bloqueada: nadie pudo seguir jugando."
                        : "Se quedó sin fichas y ganó la partida.",
                SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitleLabel.setForeground(new Color(225, 225, 225));
        subtitleLabel.setBounds(40, 184, WIDTH - 80, 24);
        content.add(subtitleLabel);

        JLabel pointsLabel = new JLabel("Puntos del ganador: " + data.getWinnerPoints(), SwingConstants.CENTER);
        pointsLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        pointsLabel.setForeground(GOLD);
        pointsLabel.setBounds(40, 212, WIDTH - 80, 28);
        content.add(pointsLabel);

        // Filas de jugadores.
        JPanel rowsPanel = new JPanel(null);
        rowsPanel.setOpaque(false);
        rowsPanel.setBounds(40, 250, WIDTH - 80, 300);
        int rowIndex = 0;
        for (MatchResultData.PlayerResult player : data.getPlayers()) {
            if (player == null) {
                continue;
            }
            JPanel row = buildPlayerRow(player);
            row.setBounds(0, rowIndex * 76, WIDTH - 80, 68);
            rowsPanel.add(row);
            rowIndex++;
        }
        content.add(rowsPanel);

        JButton btnRematch = new JButton("Revancha");
        btnRematch.setBounds(200, 574, 200, 46);
        styleButton(btnRematch);
        btnRematch.addActionListener(e -> handleRematch());
        content.add(btnRematch);

        JButton btnExit = new JButton("Salir");
        btnExit.setBounds(440, 574, 200, 46);
        styleButton(btnExit);
        btnExit.addActionListener(e -> handleExit());
        content.add(btnExit);

        pack();
        setLocationRelativeTo(owner);
    }

    public MatchResultData getData() {
        return data;
    }

    private JPanel buildPlayerRow(MatchResultData.PlayerResult player) {
        boolean winner = player.isWinner();
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(winner ? new Color(62, 48, 16) : new Color(22, 22, 26));
        row.setOpaque(true);
        row.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(winner ? GOLD_BORDER : new Color(110, 110, 110), winner ? 2 : 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 14)));

        JLabel avatar = new JLabel();
        avatar.setPreferredSize(new Dimension(60, 60));
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setForeground(GOLD);
        avatar.setFont(new Font("SansSerif", Font.BOLD, 24));
        ImageIcon icon = player.getAvatarResourcePath() == null ? null
                : ImagesSourcers.loadIcon(player.getAvatarResourcePath());
        if (icon != null) {
            avatar.setIcon(new ImageIcon(icon.getImage().getScaledInstance(56, 56, Image.SCALE_SMOOTH)));
        } else {
            String name = player.getName() == null ? "?" : player.getName();
            avatar.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        }
        row.add(avatar, BorderLayout.WEST);

        JPanel texts = new JPanel();
        texts.setOpaque(false);
        texts.setLayout(new BoxLayout(texts, BoxLayout.Y_AXIS));
        JLabel nameLabel = new JLabel(player.getName());
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        JLabel pointsLabel = new JLabel("Puntos restantes: " + player.getRemainingPoints()
                + "   ·   Fichas: " + player.getRemainingTiles());
        pointsLabel.setForeground(new Color(215, 215, 215));
        pointsLabel.setFont(new Font("SansSerif", Font.PLAIN, 14));
        texts.add(Box.createVerticalGlue());
        texts.add(nameLabel);
        texts.add(Box.createVerticalStrut(4));
        texts.add(pointsLabel);
        texts.add(Box.createVerticalGlue());
        row.add(texts, BorderLayout.CENTER);

        JLabel badge = new JLabel(winner ? "GANADOR" : "", SwingConstants.RIGHT);
        badge.setForeground(GOLD);
        badge.setFont(new Font("SansSerif", Font.BOLD, 16));
        badge.setPreferredSize(new Dimension(96, 60));
        row.add(badge, BorderLayout.EAST);
        return row;
    }

    private static String joinNames(List<String> names) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                sb.append(i == names.size() - 1 ? " y " : ", ");
            }
            sb.append(names.get(i));
        }
        return sb.toString();
    }

    private static void styleButton(JButton button) {
        button.setBackground(new Color(24, 24, 28));
        button.setForeground(GOLD);
        button.setFont(new Font("SansSerif", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GOLD_BORDER, 2, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
    }

    private void handleRematch() {
        dispose();
        if (onRematch != null) {
            onRematch.run();
        }
    }

    private void handleExit() {
        dispose();
        if (onExit != null) {
            onExit.run();
        }
    }

    /** Panel de fondo con imagen escalada y capa oscura para mejorar el contraste. */
    private static class ResultPanel extends JPanel {

        private final BufferedImage background;

        ResultPanel() {
            setOpaque(true);
            setBackground(new Color(16, 16, 20));
            background = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_FONDO_MATCH());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            if (background != null) {
                g2.drawImage(background, 0, 0, getWidth(), getHeight(), null);
            }
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    /** Trofeo dorado dibujado con Java2D. */
    private static class TrophyPanel extends JPanel {

        TrophyPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double sx = getWidth() / 104.0;
            double sy = getHeight() / 92.0;
            g2.scale(sx, sy);

            GradientPaint gold = new GradientPaint(20, 8, new Color(255, 240, 170), 84, 88, new Color(196, 138, 20));
            // Asas
            g2.setPaint(new Color(218, 165, 32));
            g2.setStroke(new java.awt.BasicStroke(5f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
            g2.drawArc(6, 14, 30, 30, 90, 180);
            g2.drawArc(68, 14, 30, 30, -90, 180);

            // Copa
            Path2D.Double cup = new Path2D.Double();
            cup.moveTo(24, 8);
            cup.lineTo(80, 8);
            cup.lineTo(76, 34);
            cup.quadTo(72, 54, 52, 60);
            cup.quadTo(32, 54, 28, 34);
            cup.closePath();
            g2.setPaint(gold);
            g2.fill(cup);

            // Brillo
            g2.setColor(new Color(255, 255, 255, 110));
            g2.fillOval(34, 16, 8, 24);

            // Tallo y base
            g2.setPaint(gold);
            g2.fillRect(47, 58, 10, 14);
            g2.fillRoundRect(34, 70, 36, 8, 6, 6);
            g2.fillRoundRect(28, 78, 48, 10, 6, 6);

            // Estrella
            g2.setColor(new Color(255, 250, 220, 220));
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));
            g2.drawString("★", 43, 42);
            g2.dispose();
        }
    }
}
