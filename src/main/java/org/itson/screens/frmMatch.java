package org.itson.screens;

import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingConstants;
import org.itson.game.GameSession;
import org.itson.game.MatchGame;
import org.itson.game.PlayerProfile;

/**
 * Pantalla de partida (esqueleto inicial; la feature match-flow la completa).
 */
public class frmMatch extends JFrame {

    private static frmMatch matchInstance;
    private MatchGame game;

    private frmMatch() {
        setTitle("Domino");
        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(1290, 730));
        setPreferredSize(new java.awt.Dimension(1290, 730));
        setResizable(false);
        setLocationRelativeTo(null);
    }

    public static synchronized frmMatch getInstance() {
        if (matchInstance == null) {
            matchInstance = new frmMatch();
        }
        return matchInstance;
    }

    public void startNewMatch() {
        GameSession session = GameSession.getInstance();
        List<PlayerProfile> profiles = new ArrayList<>(session.getProfiles());
        if (profiles.size() < 2) {
            profiles.clear();
            profiles.add(new PlayerProfile("El_Gallo"));
            profiles.add(new PlayerProfile("La_dama"));
        }
        game = new MatchGame(profiles, session.getTilesPerPlayer());
        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        JLabel label = new JLabel("Partida iniciada con " + profiles.size() + " jugadores", SwingConstants.CENTER);
        getContentPane().add(label, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
        revalidate();
        repaint();
    }

    public MatchGame getGame() {
        return game;
    }
}
