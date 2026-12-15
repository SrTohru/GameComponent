package org.itson.mvc.tile;

import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.function.Consumer;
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
    /**
     * Solo se usa desde el constructor legado TileView(Tile); la vista MVC
     * creada con TileView(TileModel) no registra ningun listener.
     */
    private TileController legacyController;

    public TileView(TileModel model) {
        this.model = model;
        setOpaque(false);
    }

    /**
     * Constructor legado solo para compatibilidad temporal con HandView (fuera
     * de este modulo). La ruta MVC obligatoria es TileView(TileModel) junto con
     * TileController/TileComponent; este constructor se eliminara cuando
     * HandView migre a TileComponent.
     *
     * @deprecated usar {@link #TileView(TileModel)}.
     */
    @Deprecated
    public TileView(Tile tile) {
        this(new TileModel(tile));
        this.legacyController = new TileController(this.model, this);
    }

    public TileModel getModel() {
        return model;
    }

    /**
     * @deprecated usar {@code getModel().getTile()} o {@code TileComponent.getTile()}.
     */
    @Deprecated
    public Tile getTile() {
        return model == null ? null : model.getTile();
    }

    /**
     * @deprecated usar {@code getModel().setSelected(...)} / {@code TileComponent.setSelected(...)}.
     */
    @Deprecated
    public void setSelected(boolean selected) {
        if (model != null) {
            model.setSelected(selected);
        }
        refresh();
    }

    /**
     * @deprecated usar {@code TileController.setOnClickListener(...)} o
     * {@code TileComponent.setOnClickListener(...)}.
     */
    @Deprecated
    public void setOnClickListener(Consumer<Tile> listener) {
        if (legacyController != null) {
            legacyController.setOnClickListener(listener);
        }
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
