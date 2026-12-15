package org.itson.mvc.player;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import org.itson.domaincomponent.domain.Tile;
import org.itson.mvc.tile.TileComponent;
import org.itson.mvc.tile.TileView;

/**
 * Vista de la mano del jugador en turno: cabecera con avatar, nombre e
 * indicador, y fila horizontal desplazable de fichas. Solo pinta/muestra el
 * estado de {@link HandModel}; los clics los gestiona {@link HandController}.
 */
public class HandView extends JPanel {

    private static final int TILE_WIDTH = 56;
    private static final int TILE_HEIGHT = 92;
    private static final int TILE_GAP = 10;
    private static final int ROW_VGAP = 4;
    private static final int CORNER_ARC = 22;

    private static final Color GOLD = new Color(0xFFC107);
    private static final Color GOLD_LIGHT = new Color(0xFFE082);
    private static final Color MUTED = new Color(168, 180, 200);

    private final HandModel model;
    private final HudAvatar avatar;
    private final JLabel titleLabel;
    private final JLabel indicatorLabel;
    private final JPanel headerPanel;
    private final JPanel tilesPanel;
    private final JLabel emptyLabel;
    private final JScrollPane scrollPane;
    private final List<TileComponent> tileComponents = new ArrayList<>();
    private final List<Tile> renderedTiles = new ArrayList<>();

    private Runnable onTileViewsChanged;
    private String renderedAvatarPath;
    private boolean avatarInitialized;

    public HandView(HandModel model) {
        this.model = Objects.requireNonNull(model, "model no puede ser null");
        setLayout(new BorderLayout(0, 2));
        setOpaque(false);
        setPreferredSize(new Dimension(1000, 160));
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        avatar = new HudAvatar(44, 14);

        titleLabel = new JLabel();
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);

        indicatorLabel = new JLabel();
        indicatorLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        indicatorLabel.setForeground(MUTED);

        headerPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        headerPanel.setOpaque(false);
        headerPanel.add(avatar);
        headerPanel.add(titleLabel);
        headerPanel.add(indicatorLabel);

        emptyLabel = new JLabel("Sin fichas");
        emptyLabel.setForeground(new Color(200, 206, 220));
        emptyLabel.setFont(new Font("SansSerif", Font.ITALIC, 15));

        tilesPanel = new TilesRowPanel();
        tilesPanel.setOpaque(false);

        scrollPane = new JScrollPane(tilesPanel,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(null);
        scrollPane.setViewportBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        scrollPane.getHorizontalScrollBar().setOpaque(false);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(20);
        scrollPane.getHorizontalScrollBar().setPreferredSize(new Dimension(0, 8));
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        scrollPane.setWheelScrollingEnabled(true);

        add(headerPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        refresh();
    }

    public HandModel getModel() {
        return model;
    }

    /** Lista no modificable de las TileView actuales (vistas de cada TileComponent). */
    public List<TileView> getTileViews() {
        List<TileView> views = new ArrayList<>();
        for (TileComponent component : tileComponents) {
            views.add(component.getTileView());
        }
        return Collections.unmodifiableList(views);
    }

    /** Lista no modificable de los TileComponent (Model/View/Controller) de la mano. */
    public List<TileComponent> getTileComponents() {
        return Collections.unmodifiableList(new ArrayList<>(tileComponents));
    }

    /**
     * El controlador se registra aqui para enganchar sus MouseListener a las
     * TileView que se crean al reconstruir la mano.
     */
    void setOnTileViewsChanged(Runnable onTileViewsChanged) {
        this.onTileViewsChanged = onTileViewsChanged;
    }

    /** Sincroniza cabecera, fichas, seleccion y atenuacion con el modelo. */
    public void refresh() {
        updateHeader();
        List<Tile> tiles = model.getTiles();
        if (!sameTiles(renderedTiles, tiles)) {
            rebuildTiles(tiles);
            if (onTileViewsChanged != null) {
                onTileViewsChanged.run();
            }
        }
        updateSelection();
        revalidate();
        repaint();
    }

    private void updateHeader() {
        String name = model.getPlayerName();
        boolean turn = model.isTurnIndicator();
        if (name == null || name.isEmpty()) {
            titleLabel.setText(turn ? "Turno de Jugador" : "Mano");
        } else {
            titleLabel.setText(turn ? "Turno de " + name : name);
        }
        titleLabel.setForeground(turn ? GOLD_LIGHT : Color.WHITE);
        indicatorLabel.setText(turn ? "\u25CF EN TURNO" : "\u25CF EN ESPERA");
        indicatorLabel.setForeground(turn ? GOLD : MUTED);

        avatar.setFallbackText(name == null ? "" : name);
        String path = model.getAvatarPath();
        if (!avatarInitialized || !Objects.equals(renderedAvatarPath, path)) {
            avatar.setResourcePath(path);
            renderedAvatarPath = path;
            avatarInitialized = true;
        }
    }

    private static boolean sameTiles(List<Tile> current, List<Tile> incoming) {
        if (current.size() != incoming.size()) {
            return false;
        }
        for (int i = 0; i < current.size(); i++) {
            if (current.get(i) != incoming.get(i)) {
                return false;
            }
        }
        return true;
    }

    private void rebuildTiles(List<Tile> tiles) {
        tilesPanel.removeAll();
        tileComponents.clear();
        renderedTiles.clear();
        renderedTiles.addAll(tiles);
        if (tiles.isEmpty()) {
            tilesPanel.add(emptyLabel);
        } else {
            for (Tile tile : tiles) {
                TileComponent component = new TileComponent(tile);
                component.setVertical(true);
                component.setSelected(false);
                tileComponents.add(component);
                tilesPanel.add(component.getTileView());
            }
        }
        tilesPanel.revalidate();
        tilesPanel.repaint();
    }

    private void updateSelection() {
        Tile selected = model.getSelectedTile();
        for (TileComponent component : tileComponents) {
            Tile t = component.getTile();
            boolean match = t != null && selected != null
                    && Objects.equals(t.getId(), selected.getId());
            component.setSelected(match);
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
        boolean turn = model.isTurnIndicator();
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        RoundRectangle2D background = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f,
                CORNER_ARC, CORNER_ARC);
        g2.setColor(new Color(12, 14, 22, 172));
        g2.fill(background);

        if (turn) {
            g2.setColor(new Color(255, 193, 7, 34));
            g2.fill(new RoundRectangle2D.Float(4f, 4f, w - 8f, 40f, 14f, 14f));
        }

        g2.setColor(turn ? new Color(255, 193, 7, 200) : new Color(255, 255, 255, 55));
        g2.setStroke(new BasicStroke(turn ? 2f : 1f));
        g2.draw(background);
        g2.dispose();
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (!model.isInputEnabled()) {
            int w = getWidth();
            int h = getHeight();
            if (w > 0 && h > 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(10, 12, 20, 130));
                g2.fill(new RoundRectangle2D.Float(0f, 0f, w, h, CORNER_ARC, CORNER_ARC));
                g2.dispose();
            }
        }
    }

    /**
     * Fila unica de fichas cuyo tamano preferido crece horizontalmente para que
     * el JScrollPane desplace en lugar de recortar cuando hay muchas fichas.
     */
    private static final class TilesRowPanel extends JPanel {

        TilesRowPanel() {
            super(new FlowLayout(FlowLayout.LEFT, TILE_GAP, ROW_VGAP));
            setOpaque(false);
        }

        @Override
        public Dimension getPreferredSize() {
            int width = TILE_GAP;
            int maxHeight = TILE_HEIGHT;
            Component[] children = getComponents();
            for (Component child : children) {
                Dimension pref = child.getPreferredSize();
                width += pref.width + TILE_GAP;
                maxHeight = Math.max(maxHeight, pref.height);
            }
            if (children.length == 0) {
                width = 120;
            }
            return new Dimension(width, maxHeight + ROW_VGAP * 2);
        }
    }
}
