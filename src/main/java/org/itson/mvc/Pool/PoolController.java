package org.itson.mvc.Pool;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.SwingUtilities;

/**
 * Controlador del pozo: escucha el clic en la vista, actualiza el cursor segun
 * el estado del modelo y notifica el callback de "comer ficha".
 */
public class PoolController extends MouseAdapter {

    private final PoolModel model;
    private final PoolView view;
    private Runnable onDrawListener;

    public PoolController(PoolModel model, PoolView view) {
        if (model == null) {
            throw new IllegalArgumentException("El modelo del pozo es obligatorio");
        }
        if (view == null) {
            throw new IllegalArgumentException("La vista del pozo es obligatoria");
        }
        this.model = model;
        this.view = view;
        view.addMouseListener(this);
        syncCursor();
    }

    public PoolModel getModel() {
        return model;
    }

    public PoolView getView() {
        return view;
    }

    public void setOnDrawListener(Runnable listener) {
        this.onDrawListener = listener;
        syncCursor();
    }

    public Runnable getOnDrawListener() {
        return onDrawListener;
    }

    /**
     * Sincroniza el cursor de la vista con el estado de habilitacion del modelo.
     */
    public void syncCursor() {
        view.setCursor(model.isDrawEnabled()
                ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
                : Cursor.getDefaultCursor());
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (!model.isDrawEnabled() || onDrawListener == null) {
            return;
        }
        if (SwingUtilities.isLeftMouseButton(e)) {
            onDrawListener.run();
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        syncCursor();
    }

    @Override
    public void mouseExited(MouseEvent e) {
        syncCursor();
    }
}
