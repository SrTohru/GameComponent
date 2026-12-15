package org.itson.mvc.tile;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JPanel;
import org.itson.domaincomponent.domain.Tile;

/**
 * Vista MVC de una ficha de domino. Solo pinta el estado de su
 * {@link TileModel} con {@link TileRenderer}; no contiene listeners ni reglas.
 * La interaccion la gestiona {@link TileController}.
 */
public class TileView extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final Dimension VERTICAL_SIZE = new Dimension(56, 92);
    private static final Dimension HORIZONTAL_SIZE = new Dimension(92, 56);

    private final TileModel model;

    public TileView(TileModel model) {
        this.model = model;
        setOpaque(false);
    }

    public TileModel getModel() {
        return model;
    }

    /** Atajo de lectura del modelo para consumidores de la vista (no modifica estado). */
    public Tile getTile() {
        return model == null ? null : model.getTile();
    }

    /** Atajo de lectura del modelo para consumidores de la vista. */
    public boolean isSelected() {
        return model != null && model.isSelected();
    }

    public void refresh() {
        revalidate();
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        boolean vertical = model == null || model.isVertical();
        return vertical ? new Dimension(VERTICAL_SIZE) : new Dimension(HORIZONTAL_SIZE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (model == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            TileRenderer.paintTile(g2, new Rectangle(0, 0, getWidth(), getHeight()), model.getTile(),
                    model.isVertical(), model.isFaceDown(), model.isSelected(), model.isPlayable());
        } finally {
            g2.dispose();
        }
    }
}
