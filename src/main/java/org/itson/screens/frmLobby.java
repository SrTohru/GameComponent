package org.itson.screens;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;
import org.itson.enums.ImagesSourcers;
import org.itson.game.GameSession;
import org.itson.game.LobbySetup;
import org.itson.game.PlayerProfile;
import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

/**
 * Lobby: permite elegir de 2 a 4 jugadores, muestra los perfiles con sus avatares
 * y guarda la configuracion en GameSession antes de iniciar la partida.
 */
public class frmLobby extends JFrame {

    private static final int WINDOW_WIDTH = 1280;
    private static final int WINDOW_HEIGHT = 720;
    private static final Integer[] PLAYER_COUNT_OPTIONS = {2, 3, 4};
    private static final int DEFAULT_PLAYER_COUNT = 4;

    private static frmLobby lobbyInstance;

    private JComboBox<Integer> cmbPlayers;
    private JTextArea txtPlayers;
    private JButton btnBack;
    private JButton btnReady;

    private frmLobby() {
        initComponents();
        refreshPlayers();
        setLocationRelativeTo(null);
    }

    public static synchronized frmLobby getInstance() {
        if (lobbyInstance == null) {
            lobbyInstance = new frmLobby();
        }
        return lobbyInstance;
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            refreshPlayers();
            setLocationRelativeTo(null);
        }
        super.setVisible(visible);
    }

    /**
     * Reconstruye la lista visible de jugadores segun la cantidad elegida y el
     * avatar seleccionado en GameSession.
     */
    public void refreshPlayers() {
        if (cmbPlayers == null || txtPlayers == null) {
            return;
        }
        int cantidad = getSelectedPlayerCount();
        try {
            List<PlayerProfile> profiles = LobbySetup.buildProfiles(
                    GameSession.getInstance().getSelectedAvatarKey(), cantidad);
            txtPlayers.setText(LobbySetup.describePlayers(profiles));
            txtPlayers.setCaretPosition(0);
        } catch (IllegalArgumentException ex) {
            txtPlayers.setText("No se pudo cargar la lista de jugadores: " + ex.getMessage());
        }
    }

    private int getSelectedPlayerCount() {
        if (cmbPlayers == null) {
            return DEFAULT_PLAYER_COUNT;
        }
        Object selected = cmbPlayers.getSelectedItem();
        return selected instanceof Integer ? (Integer) selected : DEFAULT_PLAYER_COUNT;
    }

    private void initComponents() {
        setTitle("Domino - Lobby");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel content = new JPanel(new AbsoluteLayout());
        content.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));

        JLabel lbLobby = new JLabel(ImagesSourcers.loadIcon("/lobby/sala.jpeg"));
        content.add(lbLobby, new AbsoluteConstraints(490, 50, 311, 116));

        JLabel lbTable = new JLabel(ImagesSourcers.loadIcon("/lobby/tablaInfo.jpeg"));
        content.add(lbTable, new AbsoluteConstraints(380, 240, 522, 270));

        JLabel lbPlayerCount = new JLabel("Jugadores:");
        lbPlayerCount.setFont(new Font("SansSerif", Font.BOLD, 16));
        lbPlayerCount.setForeground(new Color(255, 245, 225));
        content.add(lbPlayerCount, new AbsoluteConstraints(398, 332, 160, 22));

        cmbPlayers = new JComboBox<>(PLAYER_COUNT_OPTIONS);
        cmbPlayers.setSelectedItem(Integer.valueOf(DEFAULT_PLAYER_COUNT));
        cmbPlayers.setFont(new Font("SansSerif", Font.BOLD, 14));
        cmbPlayers.setFocusable(false);
        cmbPlayers.addActionListener(e -> refreshPlayers());
        content.add(cmbPlayers, new AbsoluteConstraints(398, 358, 70, 28));

        JLabel lbTilesInfo = new JLabel(LobbySetup.TILES_PER_PLAYER + " fichas por jugador");
        lbTilesInfo.setFont(new Font("SansSerif", Font.BOLD, 13));
        lbTilesInfo.setForeground(new Color(255, 245, 225));
        content.add(lbTilesInfo, new AbsoluteConstraints(398, 398, 168, 22));

        txtPlayers = new JTextArea();
        txtPlayers.setEditable(false);
        txtPlayers.setFocusable(false);
        txtPlayers.setFont(new Font("SansSerif", Font.BOLD, 16));
        txtPlayers.setForeground(new Color(45, 28, 14));
        txtPlayers.setBackground(new Color(255, 249, 232));
        txtPlayers.setMargin(new Insets(8, 10, 8, 10));

        JScrollPane scrollPlayers = new JScrollPane(txtPlayers);
        scrollPlayers.setBorder(BorderFactory.createLineBorder(new Color(90, 55, 25), 2));
        scrollPlayers.getViewport().setBackground(new Color(255, 249, 232));
        content.add(scrollPlayers, new AbsoluteConstraints(572, 330, 310, 160));

        btnBack = new JButton();
        btnBack.setIcon(ImagesSourcers.loadIcon("/lobby/btnVolver.jpeg"));
        btnBack.setToolTipText("Volver");
        btnBack.setBorder(BorderFactory.createEmptyBorder());
        btnBack.setBorderPainted(false);
        btnBack.setContentAreaFilled(false);
        btnBack.setFocusPainted(false);
        btnBack.setMargin(new Insets(0, 0, 0, 0));
        btnBack.addActionListener(e -> btnBackActionPerformed());
        content.add(btnBack, new AbsoluteConstraints(220, 590, 315, 89));

        btnReady = new JButton();
        btnReady.setIcon(ImagesSourcers.loadIcon("/lobby/btnListo.jpeg"));
        btnReady.setToolTipText("Listo");
        btnReady.setBorder(BorderFactory.createEmptyBorder());
        btnReady.setBorderPainted(false);
        btnReady.setContentAreaFilled(false);
        btnReady.setFocusPainted(false);
        btnReady.setMargin(new Insets(0, 0, 0, 0));
        btnReady.addActionListener(e -> btnReadyActionPerformed());
        content.add(btnReady, new AbsoluteConstraints(740, 590, 315, 89));

        JLabel lbBackground = new JLabel(ImagesSourcers.loadIcon("/lobby/fondo.jpeg"));
        content.add(lbBackground, new AbsoluteConstraints(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT));

        setContentPane(content);
        pack();
    }

    private void btnBackActionPerformed() {
        setVisible(false);
        frmHome.getInstance().setVisible(true);
    }

    private void btnReadyActionPerformed() {
        List<PlayerProfile> profiles;
        try {
            profiles = LobbySetup.buildProfiles(
                    GameSession.getInstance().getSelectedAvatarKey(), getSelectedPlayerCount());
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "No se pudo iniciar la partida: " + ex.getMessage(),
                    "Lobby",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        GameSession session = GameSession.getInstance();
        session.setProfiles(profiles);
        session.setTilesPerPlayer(LobbySetup.TILES_PER_PLAYER);
        setVisible(false);
        frmMatch match = frmMatch.getInstance();
        match.startNewMatch();
        match.setLocationRelativeTo(null);
        match.setVisible(true);
    }
}
