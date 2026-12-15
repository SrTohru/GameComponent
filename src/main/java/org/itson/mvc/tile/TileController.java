package org.itson.mvc.tile;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.Tile;

/**
 * Controlador MVC de una ficha: escucha el clic izquierdo sobre la vista,
 * actualiza el cursor segun el estado del modelo y notifica al listener.
 */
public class TileController extends MouseAdapter {

    private final TileModel model;
    private final TileView view;
    private Consumer<Tile> onClickListener;

    public TileController(TileModel model, TileView view) {
        this.model = model;
        this.view = view;
        if (view != null) {
            view.addMouseListener(this);
        }
        refreshCursor();
    }

    public void setOnClickListener(Consumer<Tile> onClickListener) {
        this.onClickListener = onClickListener;
        refreshCursor();
    }

    /**
     * Actualiza el cursor de la vista: mano cuando hay listener y la ficha no
     * esta boca abajo; cursor por defecto en otro caso.
     */
    public void refreshCursor() {
        if (view == null) {
            return;
        }
        if (onClickListener != null && model != null && !model.isFaceDown()) {
            view.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        } else {
            view.setCursor(Cursor.getDefaultCursor());
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e == null || !SwingUtilities.isLeftMouseButton(e)) {
            return;
        }
        if (model != null && !model.isFaceDown() && onClickListener != null) {
            onClickListener.accept(model.getTile());
        }
    }
}
