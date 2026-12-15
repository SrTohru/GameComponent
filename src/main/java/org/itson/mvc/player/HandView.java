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
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import org.itson.domaincomponent.domain.Tile;
import org.itson.mvc.tile.TileView;

/**
 * Mano del jugador en turno: cabecera con avatar, nombre e indicador de turno
 * y fila horizontal desplazable de fichas ({@link TileView}) clicables.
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

    private final HudAvatar avatar;
    private final JLabel titleLabel;
    private final JLabel indicatorLabel;
    private final JPanel headerPanel;
    private final JPanel tilesPanel;
    private final JLabel emptyLabel;
    private final JScrollPane scrollPane;
    private final List<TileView> tileViews = new ArrayList<>();

    private String playerName = "";
    private Tile selectedTile;
    private Consumer<Tile> onTileSelectedListener;
    private boolean inputEnabled = true;
    private boolean turnIndicator;

    public HandView() {
        setLayout(new BorderLayout(0, 2));
        setOpaque(false);
        setPreferredSize(new Dimension(1000, 160));
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));

        avatar = new HudAvatar(44, 14);

        titleLabel = new JLabel("Mano");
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

        updateHeader();
        rebuildTiles(null);
    }

    /** Nombre del jugador en turno. */
    public void setPlayerName(String name) {
        this.playerName = name == null ? "" : name.trim();
        avatar.setFallbackText(this.playerName);
        updateHeader();
        repaint();
    }

    /** Ruta de recurso classpath del avatar (ej. /avatars/El_Gallo.jpg). */
    public void setAvatarPath(String resourcePath) {
        avatar.setResourcePath(resourcePath);
        repaint();
    }

    /** Reconstruye la fila de fichas y limpia la seleccion. */
    public void setTiles(List<Tile> tiles) {
        selectedTile = null;
        rebuildTiles(tiles);
        scrollPane.getHorizontalScrollBar().setValue(0);
        revalidate();
        repaint();
    }

    private void rebuildTiles(List<Tile> tiles) {
        tilesPanel.removeAll();
        tileViews.clear();
        if (tiles == null || tiles.isEmpty()) {
            tilesPanel.add(emptyLabel);
        } else {
            for (Tile tile : tiles) {
                if (tile == null) {
                    continue;
                }
                TileView view = new TileView(tile);
                view.setVertical(true);
                view.setSelected(false);
                view.setOnClickListener(this::handleTileClick);
                tileViews.add(view);
                tilesPanel.add(view);
            }
            if (tileViews.isEmpty()) {
                tilesPanel.add(emptyLabel);
            }
        }
        tilesPanel.revalidate();
        tilesPanel.repaint();
    }

    /** Resalta la TileView cuyo id coincide con la ficha indicada (null limpia). */
    public void setSelectedTile(Tile tile) {
        this.selectedTile = tile;
        updateSelection();
        repaint();
    }

    /** Fichas actualmente mostradas en la mano (copia no modificable). */
    public List<Tile> getTiles() {
        List<Tile> tiles = new ArrayList<>();
        for (TileView view : tileViews) {
            tiles.add(view.getTile());
        }
        return Collections.unmodifiableList(tiles);
    }

    public void setOnTileSelectedListener(Consumer<Tile> listener) {
        this.onTileSelectedListener = listener;
    }

    /** Si es false ignora clics y atenua visualmente la mano. */
    public void setInputEnabled(boolean enabled) {
        this.inputEnabled = enabled;
        repaint();
    }

    /** Cambia el estilo de la cabecera segun si es el turno del jugador. */
    public void setTurnIndicator(boolean turn) {
        this.turnIndicator = turn;
        updateHeader();
        repaint();
    }

    private void handleTileClick(Tile tile) {
        if (!inputEnabled || tile == null) {
            return;
        }
        selectedTile = tile;
        updateSelection();
        repaint();
        if (onTileSelectedListener != null) {
            onTileSelectedListener.accept(tile);
        }
    }

    private void updateSelection() {
        for (TileView view : tileViews) {
            Tile t = view.getTile();
            boolean match = t != null && selectedTile != null
                    && Objects.equals(t.getId(), selectedTile.getId());
            view.setSelected(match);
        }
    }

    private void updateHeader() {
        String base = playerName.isEmpty() ? "" : playerName;
        if (base.isEmpty()) {
            titleLabel.setText(turnIndicator ? "Turno de Jugador" : "Mano");
        } else {
            titleLabel.setText(turnIndicator ? "Turno de " + base : base);
        }
        titleLabel.setForeground(turnIndicator ? GOLD_LIGHT : Color.WHITE);
        indicatorLabel.setText(turnIndicator ? "\u25CF EN TURNO" : "\u25CF EN ESPERA");
        indicatorLabel.setForeground(turnIndicator ? GOLD : MUTED);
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

        RoundRectangle2D background = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f,
                CORNER_ARC, CORNER_ARC);
        g2.setColor(new Color(12, 14, 22, 172));
        g2.fill(background);

        if (turnIndicator) {
            g2.setColor(new Color(255, 193, 7, 34));
            g2.fill(new RoundRectangle2D.Float(4f, 4f, w - 8f, 40f, 14f, 14f));
        }

        g2.setColor(turnIndicator ? new Color(255, 193, 7, 200) : new Color(255, 255, 255, 55));
        g2.setStroke(new BasicStroke(turnIndicator ? 2f : 1f));
        g2.draw(background);
        g2.dispose();
    }

    @Override
    protected void paintChildren(Graphics g) {
        super.paintChildren(g);
        if (!inputEnabled) {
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
