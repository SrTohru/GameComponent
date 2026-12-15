package org.itson.screens;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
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
import org.itson.game.LobbySetup;
import org.itson.mvc.Lobby.LobbyController;
import org.itson.mvc.Lobby.LobbyModel;
import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

/**
 * Vista del lobby: widgets Swing para elegir de 2 a 4 jugadores, lista de
 * jugadores y botones. La logica vive en LobbyController/LobbyModel.
 */
public class frmLobby extends JFrame {

    private static final int WINDOW_WIDTH = 1280;
    private static final int WINDOW_HEIGHT = 720;
    private static final Integer[] PLAYER_COUNT_OPTIONS = {2, 3, 4};

    private static frmLobby lobbyInstance;

    private LobbyController controller;
    private boolean updatingCombo;
    private JComboBox<Integer> cmbPlayers;
    private JTextArea txtPlayers;
    private JButton btnBack;
    private JButton btnReady;

    private frmLobby() {
        initComponents();
        controller = new LobbyController(this, new LobbyModel());
        cmbPlayers.addActionListener(e -> {
            if (!updatingCombo && controller != null) {
                controller.onPlayerCountChanged(getSelectedPlayerCount());
            }
        });
        btnBack.addActionListener(e -> {
            if (controller != null) {
                controller.onBackRequested();
            }
        });
        btnReady.addActionListener(e -> {
            if (controller != null) {
                controller.onReadyRequested();
            }
        });
        controller.refresh();
        setLocationRelativeTo(null);
    }

    public static synchronized frmLobby getInstance() {
        if (lobbyInstance == null) {
            lobbyInstance = new frmLobby();
        }
        return lobbyInstance;
    }

    public LobbyController getController() {
        return controller;
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible && controller != null) {
            controller.refresh();
            setLocationRelativeTo(null);
        }
        super.setVisible(visible);
    }

    /**
     * Delega en el controlador para reconstruir la lista de jugadores.
     */
    public void refreshPlayers() {
        if (controller != null) {
            controller.refresh();
        }
    }

    /**
     * @return la cantidad de jugadores seleccionada en el combo (2, 3 o 4).
     */
    public int getSelectedPlayerCount() {
        if (cmbPlayers == null) {
            return LobbyModel.DEFAULT_PLAYER_COUNT;
        }
        Object selected = cmbPlayers.getSelectedItem();
        return selected instanceof Integer ? (Integer) selected : LobbyModel.DEFAULT_PLAYER_COUNT;
    }

    /**
     * Selecciona una cantidad en el combo sin disparar eventos al controlador.
     */
    public void setSelectedPlayerCount(int playerCount) {
        if (cmbPlayers == null) {
            return;
        }
        updatingCombo = true;
        try {
            if (!Integer.valueOf(playerCount).equals(cmbPlayers.getSelectedItem())) {
                cmbPlayers.setSelectedItem(Integer.valueOf(playerCount));
            }
        } finally {
            updatingCombo = false;
        }
    }

    /**
     * Muestra el texto de la lista de jugadores.
     */
    public void setPlayerListText(String text) {
        if (txtPlayers == null) {
            return;
        }
        txtPlayers.setText(text == null ? "" : text);
        txtPlayers.setCaretPosition(0);
    }

    public String getPlayerListText() {
        return txtPlayers == null ? "" : txtPlayers.getText();
    }

    public void showMessage(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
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
        cmbPlayers.setSelectedItem(Integer.valueOf(LobbyModel.DEFAULT_PLAYER_COUNT));
        cmbPlayers.setFont(new Font("SansSerif", Font.BOLD, 14));
        cmbPlayers.setFocusable(false);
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
        content.add(btnBack, new AbsoluteConstraints(220, 590, 315, 89));

        btnReady = new JButton();
        btnReady.setIcon(ImagesSourcers.loadIcon("/lobby/btnListo.jpeg"));
        btnReady.setToolTipText("Listo");
        btnReady.setBorder(BorderFactory.createEmptyBorder());
        btnReady.setBorderPainted(false);
        btnReady.setContentAreaFilled(false);
        btnReady.setFocusPainted(false);
        btnReady.setMargin(new Insets(0, 0, 0, 0));
        content.add(btnReady, new AbsoluteConstraints(740, 590, 315, 89));

        JLabel lbBackground = new JLabel(ImagesSourcers.loadIcon("/lobby/fondo.jpeg"));
        content.add(lbBackground, new AbsoluteConstraints(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT));

        content.setComponentZOrder(lbTable, content.getComponentCount() - 2);
        content.setComponentZOrder(lbLobby, content.getComponentCount() - 3);

        setContentPane(content);
        pack();
    }
}
