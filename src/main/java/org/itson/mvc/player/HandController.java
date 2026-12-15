package org.itson.mvc.player;

import java.util.Objects;
import java.util.function.Consumer;
import org.itson.domaincomponent.domain.Tile;
import org.itson.mvc.tile.TileComponent;

/**
 * Controlador MVC de la mano: conecta el clic de cada TileComponent con el
 * modelo, refresca la vista y notifica al listener externo.
 */
public class HandController {

    private final HandModel model;
    private final HandView view;
    private Consumer<Tile> onTileSelectedListener;

    public HandController(HandModel model, HandView view) {
        this.model = Objects.requireNonNull(model, "model no puede ser null");
        this.view = Objects.requireNonNull(view, "view no puede ser null");
        this.view.setOnTileViewsChanged(this::wireTileComponents);
        refresh();
    }

    public void setOnTileSelectedListener(Consumer<Tile> listener) {
        this.onTileSelectedListener = listener;
    }

    /** Sincroniza la vista con el modelo y conecta los clics de las fichas nuevas. */
    public void refresh() {
        view.refresh();
        wireTileComponents();
    }

    public HandModel getModel() {
        return model;
    }

    public HandView getView() {
        return view;
    }

    private void wireTileComponents() {
        for (TileComponent component : view.getTileComponents()) {
            component.setOnClickListener(this::handleTileClicked);
        }
    }

    private void handleTileClicked(Tile tile) {
        if (!model.isInputEnabled() || tile == null) {
            return;
        }
        model.setSelectedTile(tile);
        view.refresh();
        if (onTileSelectedListener != null) {
            onTileSelectedListener.accept(tile);
        }
    }
}
