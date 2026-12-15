package org.itson.mvc.tile;

import java.awt.Cursor;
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
 * Vista Swing de una ficha de domino. Se pinta con {@link TileRenderer} (sin
 * recursos de imagen) y soporta seleccion, resaltado de jugable, boca abajo y
 * clic izquierdo con listener.
 */
public class TileView extends JPanel {

    private static final long serialVersionUID = 1L;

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
                if (SwingUtilities.isLeftMouseButton(e)
                        && !TileView.this.faceDown
                        && onClickListener != null) {
                    onClickListener.accept(TileView.this.tile);
                }
            }
        });
        updateCursor();
    }

    public Tile getTile() {
        return tile;
    }

    public boolean isFaceDown() {
        return faceDown;
    }

    public void setFaceDown(boolean faceDown) {
        if (this.faceDown != faceDown) {
            this.faceDown = faceDown;
            updateCursor();
            repaint();
        }
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        if (this.selected != selected) {
            this.selected = selected;
            repaint();
        }
    }

    public boolean isPlayable() {
        return playable;
    }

    public void setPlayable(boolean playable) {
        if (this.playable != playable) {
            this.playable = playable;
            repaint();
        }
    }

    public boolean isVertical() {
        return vertical;
    }

    public void setVertical(boolean vertical) {
        if (this.vertical != vertical) {
            this.vertical = vertical;
            revalidate();
            repaint();
        }
    }

    public void setOnClickListener(Consumer<Tile> onClickListener) {
        this.onClickListener = onClickListener;
        updateCursor();
    }

    public void refresh() {
        revalidate();
        repaint();
    }

    private void updateCursor() {
        if (onClickListener != null && !faceDown) {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    @Override
    public Dimension getPreferredSize() {
        return vertical ? new Dimension(VERTICAL_SIZE) : new Dimension(HORIZONTAL_SIZE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            TileRenderer.paintTile(g2, new Rectangle(0, 0, getWidth(), getHeight()), tile,
                    vertical, faceDown, selected, playable);
        } finally {
            g2.dispose();
        }
    }
}
