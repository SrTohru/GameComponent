package org.itson.screens;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.Border;
import org.itson.enums.ImagesSourcers;
import org.itson.mvc.AvatarSelection.AvatarSelectionController;
import org.itson.mvc.AvatarSelection.AvatarSelectionModel;
import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

/**
 * Vista de seleccion de avatar del jugador 1. Solo contiene widgets Swing y
 * delega la logica en AvatarSelectionController.
 */
public class frmAvatarSelection extends JFrame {

    private static final int WINDOW_WIDTH = 1280;
    private static final int WINDOW_HEIGHT = 720;
    private static final int AVATAR_WIDTH = 147;
    private static final int AVATAR_HEIGHT = 220;
    private static final int BORDER_WIDTH = 5;
    private static final Color HIGHLIGHT_COLOR = new Color(255, 196, 0);

    private static frmAvatarSelection avatarSelectionInstance;

    private final Map<String, JButton> avatarButtons = new LinkedHashMap<>();
    private final Border selectedBorder = BorderFactory.createLineBorder(HIGHLIGHT_COLOR, BORDER_WIDTH);
    private final Border unselectedBorder = BorderFactory.createEmptyBorder(BORDER_WIDTH, BORDER_WIDTH, BORDER_WIDTH, BORDER_WIDTH);
    private final Border unselectedPreviewBorder = BorderFactory.createLineBorder(new Color(90, 60, 30), BORDER_WIDTH);

    private AvatarSelectionController controller;
    private JLabel avatarSeleccionado;
    private JButton unirse;

    private frmAvatarSelection() {
        initComponents();
        controller = new AvatarSelectionController(this, new AvatarSelectionModel());
        unirse.addActionListener(e -> controller.onContinueRequested());
        for (Map.Entry<String, JButton> entry : avatarButtons.entrySet()) {
            String avatarKey = entry.getKey();
            entry.getValue().addActionListener(e -> controller.onAvatarSelected(avatarKey));
        }
        controller.syncFromSession();
        setLocationRelativeTo(null);
    }

    public static synchronized frmAvatarSelection getInstance() {
        if (avatarSelectionInstance == null) {
            avatarSelectionInstance = new frmAvatarSelection();
        }
        return avatarSelectionInstance;
    }

    public AvatarSelectionController getController() {
        return controller;
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible && controller != null) {
            controller.syncFromSession();
            setLocationRelativeTo(null);
        }
        super.setVisible(visible);
    }

    private void initComponents() {
        setTitle("Domino - Seleccion de avatar");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel fondoPanel = new JPanel(new AbsoluteLayout());
        fondoPanel.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        fondoPanel.setMinimumSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        fondoPanel.setMaximumSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));

        JLabel titulo = new JLabel("Iniciar sesión", SwingConstants.CENTER);
        titulo.setFont(new Font("SansSerif", Font.PLAIN, 48));
        titulo.setForeground(Color.BLACK);
        fondoPanel.add(titulo, new AbsoluteConstraints(470, 10, 340, 60));

        JLabel tituloMenor = new JLabel("Escoge tu avatar", SwingConstants.CENTER);
        tituloMenor.setFont(new Font("SansSerif", Font.PLAIN, 24));
        tituloMenor.setForeground(Color.BLACK);
        fondoPanel.add(tituloMenor, new AbsoluteConstraints(470, 78, 340, 32));

        // Misma disposicion visual que el diseno original (dos filas de 4 avatares).
        String[][] grid = {
            {"El_Gallo", "El_borracho", "La_dama", "El_apache"},
            {"El_Valiente", "La_chalupa", "El_diablito", "El_sol"}
        };
        int[] columnasX = {340, 510, 680, 850};
        int[] filasY = {120, 360};
        for (int fila = 0; fila < grid.length; fila++) {
            for (int col = 0; col < grid[fila].length; col++) {
                String avatarKey = grid[fila][col];
                JButton boton = createAvatarButton(avatarKey);
                avatarButtons.put(avatarKey, boton);
                fondoPanel.add(boton, new AbsoluteConstraints(
                        columnasX[col] - BORDER_WIDTH,
                        filasY[fila] - BORDER_WIDTH,
                        AVATAR_WIDTH + BORDER_WIDTH * 2,
                        AVATAR_HEIGHT + BORDER_WIDTH * 2));
            }
        }

        JLabel tituloSeleccion = new JLabel("Tu seleccion", SwingConstants.CENTER);
        tituloSeleccion.setFont(new Font("SansSerif", Font.PLAIN, 38));
        tituloSeleccion.setForeground(Color.BLACK);
        fondoPanel.add(tituloSeleccion, new AbsoluteConstraints(25, 132, 290, 48));

        avatarSeleccionado = new JLabel("", SwingConstants.CENTER);
        avatarSeleccionado.setOpaque(true);
        avatarSeleccionado.setBackground(new Color(255, 248, 225, 210));
        avatarSeleccionado.setForeground(new Color(60, 35, 10));
        avatarSeleccionado.setFont(new Font("SansSerif", Font.BOLD, 16));
        avatarSeleccionado.setBorder(unselectedPreviewBorder);
        fondoPanel.add(avatarSeleccionado, new AbsoluteConstraints(
                70 - BORDER_WIDTH,
                250 - BORDER_WIDTH,
                AVATAR_WIDTH + BORDER_WIDTH * 2,
                AVATAR_HEIGHT + BORDER_WIDTH * 2));

        unirse = new JButton("Ir al lobby");
        unirse.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        unirse.setFocusPainted(false);
        fondoPanel.add(unirse, new AbsoluteConstraints(490, 620, 300, 68));

        JLabel fondo = new JLabel(ImagesSourcers.loadIcon("/home/fondo.jpeg"));
        fondoPanel.add(fondo, new AbsoluteConstraints(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT));

        setContentPane(fondoPanel);
        pack();
    }

    private JButton createAvatarButton(String avatarKey) {
        JButton boton = new JButton();
        boton.setIcon(ImagesSourcers.loadIcon(ImagesSourcers.getAvatarResourcePath(avatarKey)));
        boton.setToolTipText(avatarKey);
        boton.setFocusPainted(false);
        boton.setContentAreaFilled(false);
        boton.setBorderPainted(true);
        boton.setMargin(new Insets(0, 0, 0, 0));
        boton.setBorder(unselectedBorder);
        return boton;
    }

    /**
     * Resalta el avatar seleccionado y actualiza la vista previa.
     * Si avatarKey es null muestra el estado "sin avatar".
     */
    public void showSelection(String avatarKey) {
        for (Map.Entry<String, JButton> entry : avatarButtons.entrySet()) {
            boolean selected = entry.getKey().equals(avatarKey);
            entry.getValue().setBorder(selected ? selectedBorder : unselectedBorder);
        }
        if (avatarKey != null && avatarButtons.containsKey(avatarKey)) {
            avatarSeleccionado.setIcon(ImagesSourcers.loadIcon(
                    ImagesSourcers.getAvatarResourcePath(avatarKey)));
            avatarSeleccionado.setText("");
            avatarSeleccionado.setBorder(selectedBorder);
        } else {
            avatarSeleccionado.setIcon(null);
            avatarSeleccionado.setText("<html><center>Sin avatar<br>seleccionado</center></html>");
            avatarSeleccionado.setBorder(unselectedPreviewBorder);
        }
        avatarSeleccionado.revalidate();
        avatarSeleccionado.repaint();
    }

    public void showWarning(String message, String title) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.WARNING_MESSAGE);
    }
}
