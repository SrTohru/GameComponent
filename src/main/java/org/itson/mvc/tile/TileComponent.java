package org.itson.mvc.tile;

import java.util.function.Consumer;
import org.itson.domaincomponent.domain.Tile;

/**
 * Fachada MVC de una ficha de domino: construye y expone Model, View y
 * Controller, y coordina los cambios de estado entre ellos.
 */
public class TileComponent {

    private final TileModel tileModel;
    private final TileView tileView;
    private final TileController tileController;

    public TileComponent(Tile tile) {
        this.tileModel = new TileModel(tile);
        this.tileView = new TileView(tileModel);
        this.tileController = new TileController(tileModel, tileView);
    }

    public Tile getTile() {
        return tileModel.getTile();
    }

    public void setFaceDown(boolean faceDown) {
        tileModel.setFaceDown(faceDown);
        tileController.refreshCursor();
        tileView.refresh();
    }

    public void setSelected(boolean selected) {
        tileModel.setSelected(selected);
        tileView.refresh();
    }

    public boolean isSelected() {
        return tileModel.isSelected();
    }

    public void setPlayable(boolean playable) {
        tileModel.setPlayable(playable);
        tileView.refresh();
    }

    public void setVertical(boolean vertical) {
        tileModel.setVertical(vertical);
        tileView.refresh();
    }

    public void setOnClickListener(Consumer<Tile> listener) {
        tileController.setOnClickListener(listener);
    }

    public TileView getTileView() {
        return tileView;
    }

    public TileModel getTileModel() {
        return tileModel;
    }

    public TileController getTileController() {
        return tileController;
    }

    public void refresh() {
        tileController.refreshCursor();
        tileView.refresh();
    }
}
