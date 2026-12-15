package org.itson.mvc.player;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Image;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import org.itson.domaincomponent.domain.Tile;
import org.itson.enums.ImagesSourcers;
import org.itson.mvc.tile.TileView;

/**
 * Mano del jugador en turno (esqueleto inicial; la feature player-hud la completa).
 */
public class HandView extends JPanel {

    private final JLabel avatarLabel;
    private final JLabel titleLabel;
    private final JPanel tilesPanel;
    private final List<TileView> tileViews = new ArrayList<>();
    private Tile selectedTile;
    private Consumer<Tile> onTileSelectedListener;
    private boolean inputEnabled = true;

    public HandView() {
        setLayout(new BorderLayout(8, 4));
        setOpaque(false);
        setPreferredSize(new Dimension(1000, 140));

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        header.setOpaque(false);
        avatarLabel = new JLabel();
        titleLabel = new JLabel("Mano");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        header.add(avatarLabel);
        header.add(titleLabel);

        tilesPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        tilesPanel.setOpaque(false);
        JScrollPane scroll = new JScrollPane(tilesPanel, JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);

        add(header, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
    }

    public void setPlayerName(String name) {
        titleLabel.setText(name == null ? "" : name);
    }

    public void setAvatarPath(String resourcePath) {
        ImageIcon icon = resourcePath == null ? null : ImagesSourcers.loadIcon(resourcePath);
        if (icon != null) {
            avatarLabel.setIcon(new ImageIcon(icon.getImage().getScaledInstance(42, 42, Image.SCALE_SMOOTH)));
        } else {
            avatarLabel.setIcon(null);
        }
    }

    public void setTiles(List<Tile> tiles) {
        tilesPanel.removeAll();
        tileViews.clear();
        selectedTile = null;
        if (tiles != null) {
            for (Tile tile : tiles) {
                TileView view = new TileView(tile);
                view.setOnClickListener(this::handleTileClick);
                tileViews.add(view);
                tilesPanel.add(view);
            }
        }
        revalidate();
        repaint();
    }

    private void handleTileClick(Tile tile) {
        if (!inputEnabled) {
            return;
        }
        selectedTile = tile;
        updateSelection();
        if (onTileSelectedListener != null) {
            onTileSelectedListener.accept(tile);
        }
    }

    public void setSelectedTile(Tile tile) {
        this.selectedTile = tile;
        updateSelection();
    }

    private void updateSelection() {
        for (TileView view : tileViews) {
            Tile t = view.getTile();
            view.setSelected(t != null && selectedTile != null && Objects.equals(t.getId(), selectedTile.getId()));
        }
    }

    public void setOnTileSelectedListener(Consumer<Tile> listener) {
        this.onTileSelectedListener = listener;
    }

    public void setInputEnabled(boolean enabled) {
        this.inputEnabled = enabled;
    }

    public void setTurnIndicator(boolean turn) {
        titleLabel.setForeground(turn ? new Color(0xFFE082) : Color.WHITE);
    }
}
