package org.itson.screens;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Image;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import org.itson.enums.ImagesSourcers;
import org.itson.mvc.AvatarSelection.AvatarSelectionModel;
import org.itson.mvc.AvatarSelection.HomeController;
import org.netbeans.lib.awtextra.AbsoluteConstraints;
import org.netbeans.lib.awtextra.AbsoluteLayout;

/**
 * Vista de inicio: muestra el avatar elegido y delega la navegacion en HomeController.
 */
public class frmHome extends JFrame {

    private static final int WINDOW_WIDTH = 1280;
    private static final int WINDOW_HEIGHT = 720;
    private static final int AVATAR_PREVIEW_WIDTH = 120;
    private static final int AVATAR_PREVIEW_HEIGHT = 180;

    private static frmHome homeInstance;

    private HomeController controller;
    private JLabel lblSelectedAvatar;
    private JLabel lblSelectedName;
    private JButton btnJoin;
    private JButton btnRegresar;

    private frmHome() {
        initComponents();
        controller = new HomeController(this, new AvatarSelectionModel());
        btnJoin.addActionListener(e -> controller.onJoinRequested());
        btnRegresar.addActionListener(e -> controller.onBackRequested());
        controller.refreshFromSession();
        setLocationRelativeTo(null);
    }

    public static synchronized frmHome getInstance() {
        if (homeInstance == null) {
            homeInstance = new frmHome();
        }
        return homeInstance;
    }

    public HomeController getController() {
        return controller;
    }

    @Override
    public void setVisible(boolean visible) {
        if (visible && controller != null) {
            controller.refreshFromSession();
            setLocationRelativeTo(null);
        }
        super.setVisible(visible);
    }

    /**
     * Muestra el avatar y nombre elegidos en la vista previa (lo llama el controller).
     */
    public void showSelectedAvatar(String avatarKey) {
        ImageIcon icon = ImagesSourcers.loadIcon(ImagesSourcers.getAvatarResourcePath(avatarKey));
        lblSelectedAvatar.setIcon(scaleIcon(icon, AVATAR_PREVIEW_WIDTH, AVATAR_PREVIEW_HEIGHT));
        lblSelectedName.setText(avatarKey);
    }

    /**
     * Muestra el estado sin avatar seleccionado.
     */
    public void showNoAvatar() {
        lblSelectedAvatar.setIcon(null);
        lblSelectedName.setText("Sin avatar");
    }

    private static ImageIcon scaleIcon(ImageIcon icon, int width, int height) {
        if (icon == null) {
            return null;
        }
        Image scaled = icon.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaled);
    }

    private void initComponents() {
        setTitle("Domino - Inicio");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel jPanel2 = new JPanel(new AbsoluteLayout());
        jPanel2.setPreferredSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));

        btnJoin = new JButton();
        btnJoin.setIcon(ImagesSourcers.loadIcon("/home/btnUnirse.jpg"));
        btnJoin.setToolTipText("Unirse");
        btnJoin.setBorder(BorderFactory.createEmptyBorder());
        btnJoin.setBorderPainted(false);
        btnJoin.setContentAreaFilled(false);
        btnJoin.setFocusPainted(false);
        btnJoin.setMargin(new Insets(0, 0, 0, 0));
        jPanel2.add(btnJoin, new AbsoluteConstraints(480, 580, 330, 102));

        btnRegresar = new JButton();
        btnRegresar.setIcon(ImagesSourcers.loadIcon("/home/btnRegresar.jpg"));
        btnRegresar.setToolTipText("Regresar");
        btnRegresar.setBorder(BorderFactory.createEmptyBorder());
        btnRegresar.setBorderPainted(false);
        btnRegresar.setContentAreaFilled(false);
        btnRegresar.setFocusPainted(false);
        btnRegresar.setMargin(new Insets(0, 0, 0, 0));
        jPanel2.add(btnRegresar, new AbsoluteConstraints(990, 640, 243, 71));

        JLabel lbNmatch = new JLabel("Numero");
        lbNmatch.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lbNmatch.setForeground(Color.WHITE);
        jPanel2.add(lbNmatch, new AbsoluteConstraints(380, 380, 110, 30));

        JLabel lbPlayersQuantity = new JLabel("Cantidad");
        lbPlayersQuantity.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lbPlayersQuantity.setForeground(Color.WHITE);
        jPanel2.add(lbPlayersQuantity, new AbsoluteConstraints(560, 380, 110, 30));

        JLabel lbGameStatus = new JLabel("Estado");
        lbGameStatus.setFont(new Font("SansSerif", Font.PLAIN, 18));
        lbGameStatus.setForeground(Color.WHITE);
        jPanel2.add(lbGameStatus, new AbsoluteConstraints(740, 380, 130, 30));

        JLabel lbBuscar = new JLabel(ImagesSourcers.loadIcon("/home/lbBuscar.jpg"));
        jPanel2.add(lbBuscar, new AbsoluteConstraints(380, 30, 524, 89));

        JLabel lbInfoPartida = new JLabel(ImagesSourcers.loadIcon("/home/infoPartida.jpg"));
        jPanel2.add(lbInfoPartida, new AbsoluteConstraints(480, 160, 321, 47));

        JLabel lbTablaInfo = new JLabel(ImagesSourcers.loadIcon("/home/tablaInfo.jpg"));
        jPanel2.add(lbTablaInfo, new AbsoluteConstraints(370, 260, 549, 203));

        JPanel preview = new JPanel(new AbsoluteLayout());
        preview.setOpaque(false);

        JLabel lbPlayerTitle = new JLabel("Jugador 1", SwingConstants.CENTER);
        lbPlayerTitle.setFont(new Font("SansSerif", Font.BOLD, 24));
        lbPlayerTitle.setForeground(Color.WHITE);
        preview.add(lbPlayerTitle, new AbsoluteConstraints(0, 0, 250, 32));

        lblSelectedAvatar = new JLabel("", SwingConstants.CENTER);
        lblSelectedAvatar.setBorder(BorderFactory.createLineBorder(new Color(255, 196, 0), 3));
        preview.add(lblSelectedAvatar, new AbsoluteConstraints(
                62, 42, AVATAR_PREVIEW_WIDTH + 6, AVATAR_PREVIEW_HEIGHT + 6));

        lblSelectedName = new JLabel("", SwingConstants.CENTER);
        lblSelectedName.setFont(new Font("SansSerif", Font.BOLD, 22));
        lblSelectedName.setForeground(Color.WHITE);
        preview.add(lblSelectedName, new AbsoluteConstraints(0, 236, 250, 32));

        jPanel2.add(preview, new AbsoluteConstraints(40, 120, 250, 280));

        JLabel fondo = new JLabel(ImagesSourcers.loadIcon("/home/fondo.jpeg"));
        jPanel2.add(fondo, new AbsoluteConstraints(0, 0, WINDOW_WIDTH, WINDOW_HEIGHT));

        setContentPane(jPanel2);
        pack();
    }
}
