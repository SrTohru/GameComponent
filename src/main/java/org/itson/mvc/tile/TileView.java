package org.itson.mvc.tile;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.Tile;

/**
 * Vista de una ficha de domino: dibuja con TileRenderer, soporta seleccion, resaltado y clic.
 */
public class TileView extends JPanel {

    private static final Dimension VERTICAL_SIZE = new Dimension(56, 92);
    private static final Dimension HORIZONTAL_SIZE = new Dimension(92, 56);

    private final Tile tile;
    private boolean faceDown;
    private boolean selected;
    private boolean playable;
    private boolean vertical = true;
    private Consumer<Tile> onClickListener;

    public TileView(Tile tile) {
        this(tile, false);
    }

    public TileView(Tile tile, boolean faceDown) {
        this.tile = tile;
        this.faceDown = faceDown;
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && !TileView.this.faceDown && onClickListener != null) {
                    onClickListener.accept(TileView.this.tile);
                }
            }
        });
    }

    public Tile getTile() {
        return tile;
    }

    public boolean isFaceDown() {
        return faceDown;
    }

    public void setFaceDown(boolean faceDown) {
        this.faceDown = faceDown;
        repaint();
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        repaint();
    }

    public boolean isPlayable() {
        return playable;
    }

    public void setPlayable(boolean playable) {
        this.playable = playable;
        repaint();
    }

    public boolean isVertical() {
        return vertical;
    }

    public void setVertical(boolean vertical) {
        this.vertical = vertical;
        revalidate();
        repaint();
    }

    public void setOnClickListener(Consumer<Tile> onClickListener) {
        this.onClickListener = onClickListener;
    }

    public void refresh() {
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        return vertical ? VERTICAL_SIZE : HORIZONTAL_SIZE;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        TileRenderer.paintTile(g2, new Rectangle(0, 0, getWidth(), getHeight()), tile, vertical,
                faceDown, selected, playable);
        g2.dispose();
    }
}
