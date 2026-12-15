package org.itson.screens;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.WindowConstants;
import org.itson.enums.ImagesSourcers;
import org.itson.mvc.Match.MatchController;
import org.itson.mvc.Match.MatchModel;
import org.itson.mvc.Pool.PoolComponent;
import org.itson.mvc.board.BoardComponent;
import org.itson.mvc.player.HandComponent;
import org.itson.mvc.player.PlayerInfoComponent;

/**
 * Vista de la partida local (hot-seat): contiene los widgets (tablero, pozo,
 * mano, tarjetas de jugadores, botones, estado y pausa) y delega todos los
 * eventos en su MatchController. No contiene reglas de juego ni accede al
 * dominio directamente.
 */
public class frmMatch extends JFrame {

    private static final int WINDOW_WIDTH = 1290;
    private static final int WINDOW_HEIGHT = 730;

    /** Posiciones de las tarjetas de jugador (0 abajo-izquierda, 1 arriba-izquierda, 2 arriba, 3 derecha). */
    private static final Rectangle[] PLAYER_SLOTS = {
        new Rectangle(2, 448, 200, 90),
        new Rectangle(2, 104, 200, 90),
        new Rectangle(86, 4, 200, 90),
        new Rectangle(1086, 336, 200, 90)
    };

    private static frmMatch matchInstance;

    private final MatchController controller;

    private final JPanel content;
    private final JLabel backgroundLabel;
    private final BoardComponent boardComponent;
    private final PoolComponent poolComponent;
    private final HandComponent handComponent;
    private final List<PlayerInfoComponent> playerComponents = new ArrayList<>();
    private final JButton pauseButton;
    private final JButton btnDraw;
    private final JButton btnPass;
    private final JPanel statusPanel;
    private final JTextArea statusArea;

    private frmMatch() {
        setTitle("Dominó");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        content = new JPanel(null);
        content.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        content.setBackground(new Color(10, 40, 25));
        setContentPane(content);

        // Fondo (se envía al final del z-order para que quede detrás de todo).
        backgroundLabel = new JLabel();
        backgroundLabel.setBounds(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT);
        BufferedImage fondo = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_FONDO_MATCH());
        if (fondo != null) {
            backgroundLabel.setIcon(new ImageIcon(fondo.getScaledInstance(WINDOW_WIDTH, WINDOW_HEIGHT, Image.SCALE_SMOOTH)));
        } else {
            backgroundLabel.setOpaque(true);
            backgroundLabel.setBackground(new Color(10, 45, 30));
        }
        content.add(backgroundLabel);

        // Botón de pausa (arriba a la izquierda).
        pauseButton = new JButton();
        pauseButton.setToolTipText("Pausar y volver al lobby");
        pauseButton.setBounds(10, 12, 58, 58);
        pauseButton.setBorderPainted(false);
        pauseButton.setContentAreaFilled(false);
        pauseButton.setFocusPainted(false);
        pauseButton.setOpaque(false);
        pauseButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        ImageIcon pauseIcon = ImagesSourcers.loadIcon(ImagesSourcers.getSOURCE_IMAGE_PAUSA());
        if (pauseIcon != null) {
            pauseButton.setIcon(new ImageIcon(pauseIcon.getImage().getScaledInstance(48, 48, Image.SCALE_SMOOTH)));
        } else {
            pauseButton.setText("II");
            pauseButton.setForeground(new Color(255, 215, 90));
            pauseButton.setFont(new Font("SansSerif", Font.BOLD, 22));
        }
        content.add(pauseButton);

        // Etiqueta de estado (arriba, texto claro sobre fondo oscuro).
        statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(16, 16, 20));
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(212, 175, 55), 2, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        statusPanel.setBounds(300, 12, 984, 62);
        statusArea = new JTextArea();
        statusArea.setEditable(false);
        statusArea.setFocusable(false);
        statusArea.setOpaque(false);
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);
        statusArea.setForeground(Color.WHITE);
        statusArea.setFont(new Font("SansSerif", Font.BOLD, 15));
        statusArea.setBorder(null);
        statusPanel.add(statusArea, BorderLayout.CENTER);
        content.add(statusPanel);

        // Tablero.
        boardComponent = new BoardComponent();
        boardComponent.getBoardView().setBounds(205, 100, 880, 430);
        content.add(boardComponent.getBoardView());

        // Pozo.
        poolComponent = new PoolComponent();
        poolComponent.getPoolView().setBounds(1105, 110, 170, 215);
        content.add(poolComponent.getPoolView());

        // Mano del jugador en turno.
        handComponent = new HandComponent();
        handComponent.getHandView().setBounds(140, 555, 1010, 165);
        content.add(handComponent.getHandView());

        // Botones de acción.
        btnDraw = new JButton("Comer ficha");
        btnDraw.setBounds(1084, 448, 200, 42);
        styleActionButton(btnDraw);
        content.add(btnDraw);

        btnPass = new JButton("Pasar turno");
        btnPass.setBounds(1084, 496, 200, 42);
        styleActionButton(btnPass);
        content.add(btnPass);

        // Controlador MVC: todos los eventos de la vista se delegan en él.
        controller = new MatchController(this);

        boardComponent.setOnSideClickListener(side -> controller.onBoardSideClicked(side));
        handComponent.setOnTileSelectedListener(tile -> controller.onTileSelected(tile));
        poolComponent.setOnDrawListener(() -> controller.onDrawRequested());
        btnDraw.addActionListener(e -> controller.onDrawRequested());
        btnPass.addActionListener(e -> controller.onPassRequested());
        pauseButton.addActionListener(e -> controller.onPauseRequested());

        // Estado inicial (sin partida iniciada).
        boardComponent.setSelectedTile(null);
        boardComponent.setInputEnabled(false);
        boardComponent.refresh();
        poolComponent.setRemainingCount(0);
        poolComponent.setDrawEnabled(false);
        poolComponent.refresh();
        handComponent.setPlayerName("");
        handComponent.setAvatarPath(null);
        handComponent.setTiles(java.util.Collections.emptyList());
        handComponent.setInputEnabled(false);
        handComponent.setSelectedTile(null);
        handComponent.setTurnIndicator(false);
        handComponent.refresh();
        btnDraw.setEnabled(false);
        btnPass.setEnabled(false);
        setStatusMessage("Sin partida iniciada.");

        sendBackgroundToBack();
        pack();
        setLocationRelativeTo(null);
    }

    public static synchronized frmMatch getInstance() {
        if (matchInstance == null) {
            matchInstance = new frmMatch();
        }
        return matchInstance;
    }

    /**
     * Inicia una partida nueva delegando en el controlador (lee GameSession,
     * crea el modelo y reconfigura todas las vistas). Puede llamarse varias
     * veces (revancha, volver al lobby y jugar otra partida).
     */
    public void startNewMatch() {
        controller.startNewMatch();
    }

    public MatchController getMatchController() {
        return controller;
    }

    public MatchModel getMatchModel() {
        return controller.getModel();
    }

    // ------------------------------------------------------------------
    // Acceso a componentes y métodos de actualización usados por el controller
    // ------------------------------------------------------------------

    public BoardComponent getBoardComponent() {
        return boardComponent;
    }

    public PoolComponent getPoolComponent() {
        return poolComponent;
    }

    public HandComponent getHandComponent() {
        return handComponent;
    }

    public List<PlayerInfoComponent> getPlayerInfoComponents() {
        return playerComponents;
    }

    /**
     * Reemplaza las tarjetas de jugadores visibles por las indicadas (2..4),
     * colocándolas en sus posiciones alrededor del tablero.
     */
    public void setPlayerInfoComponents(List<PlayerInfoComponent> components) {
        for (PlayerInfoComponent component : playerComponents) {
            if (component != null && component.getPlayerInfoPanel() != null) {
                content.remove(component.getPlayerInfoPanel());
            }
        }
        playerComponents.clear();
        if (components != null) {
            for (int i = 0; i < components.size() && i < PLAYER_SLOTS.length; i++) {
                PlayerInfoComponent component = components.get(i);
                if (component == null) {
                    continue;
                }
                JPanel panel = component.getPlayerInfoPanel();
                panel.setBounds(PLAYER_SLOTS[i]);
                panel.setVisible(true);
                content.add(panel);
                playerComponents.add(component);
            }
        }
        sendBackgroundToBack();
        content.revalidate();
        content.repaint();
    }

    public void setStatusMessage(String message) {
        statusArea.setText(message == null ? "" : message);
        statusArea.setCaretPosition(0);
    }

    public void setActionButtonsEnabled(boolean drawEnabled, boolean passEnabled) {
        btnDraw.setEnabled(drawEnabled);
        btnPass.setEnabled(passEnabled);
    }

    public void setPauseEnabled(boolean enabled) {
        pauseButton.setEnabled(enabled);
    }

    public boolean confirmPause() {
        int choice = JOptionPane.showConfirmDialog(this,
                "¿Pausar la partida y volver al lobby?",
                "Pausa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    public void showResultsDialog(frmResults dialog) {
        if (dialog != null) {
            dialog.setVisible(true);
        }
    }

    public void hideWindow() {
        setVisible(false);
    }

    public void refreshView() {
        content.revalidate();
        content.repaint();
    }

    private void sendBackgroundToBack() {
        if (backgroundLabel != null && backgroundLabel.getParent() == content) {
            content.setComponentZOrder(backgroundLabel, content.getComponentCount() - 1);
        }
    }

    private static void styleActionButton(JButton button) {
        button.setBackground(new Color(24, 24, 28));
        button.setForeground(new Color(255, 215, 90));
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(212, 175, 55), 2, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
    }
}
