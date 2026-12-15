package org.itson.mvc.player;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.Tile;
import org.itson.mvc.tile.TileView;

/**
 * Controlador de la mano: escucha los clics de las fichas, actualiza el modelo,
 * refresca la vista y notifica al listener externo.
 */
public class HandController {

    private final HandModel model;
    private final HandView view;
    private final Set<TileView> wiredViews = Collections.newSetFromMap(new IdentityHashMap<>());
    private final MouseAdapter tileClickListener = new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (!SwingUtilities.isLeftMouseButton(e)) {
                return;
            }
            if (e.getComponent() instanceof TileView tileView) {
                handleTileClicked(tileView);
            }
        }
    };
    private Consumer<Tile> onTileSelectedListener;

    public HandController(HandModel model, HandView view) {
        this.model = Objects.requireNonNull(model, "model no puede ser null");
        this.view = Objects.requireNonNull(view, "view no puede ser null");
        this.view.setOnTileViewsChanged(this::wireTileViews);
        refresh();
    }

    public void setOnTileSelectedListener(Consumer<Tile> listener) {
        this.onTileSelectedListener = listener;
    }

    /** Sincroniza la vista con el modelo y engancha los clics de las fichas nuevas. */
    public void refresh() {
        view.refresh();
        wireTileViews();
    }

    public HandModel getModel() {
        return model;
    }

    public HandView getView() {
        return view;
    }

    private void wireTileViews() {
        boolean enabled = model.isInputEnabled();
        for (TileView tileView : view.getTileViews()) {
            if (wiredViews.add(tileView)) {
                tileView.addMouseListener(tileClickListener);
            }
            tileView.setCursor(Cursor.getPredefinedCursor(
                    enabled ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
        }
    }

    private void handleTileClicked(TileView tileView) {
        if (!model.isInputEnabled()) {
            return;
        }
        Tile tile = tileView.getTile();
        if (tile == null) {
            return;
        }
        model.setSelectedTile(tile);
        view.refresh();
        if (onTileSelectedListener != null) {
            onTileSelectedListener.accept(tile);
        }
    }
}
