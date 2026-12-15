package org.itson.mvc.player;

import java.util.List;
import java.util.function.Consumer;
import org.itson.domaincomponent.domain.Tile;

/**
 * Fachada MVC de la mano del jugador: coordina HandModel, HandView y HandController.
 */
public class HandComponent {

    private final HandModel handModel;
    private final HandView handView;
    private final HandController handController;

    public HandComponent() {
        this.handModel = new HandModel();
        this.handView = new HandView(handModel);
        this.handController = new HandController(handModel, handView);
    }

    public void setPlayerName(String name) {
        handModel.setPlayerName(name);
        handController.refresh();
    }

    public void setAvatarPath(String resourcePath) {
        handModel.setAvatarPath(resourcePath);
        handController.refresh();
    }

    public void setTiles(List<Tile> tiles) {
        handModel.setTiles(tiles);
        handController.refresh();
    }

    public void setSelectedTile(Tile tile) {
        handModel.setSelectedTile(tile);
        handController.refresh();
    }

    public void setOnTileSelectedListener(Consumer<Tile> listener) {
        handController.setOnTileSelectedListener(listener);
    }

    public void setInputEnabled(boolean enabled) {
        handModel.setInputEnabled(enabled);
        handController.refresh();
    }

    public void setTurnIndicator(boolean turn) {
        handModel.setTurnIndicator(turn);
        handController.refresh();
    }

    public void refresh() {
        handController.refresh();
    }

    public List<Tile> getTiles() {
        return handModel.getTiles();
    }

    public HandView getHandView() {
        return handView;
    }

    public HandModel getHandModel() {
        return handModel;
    }

    public HandController getHandController() {
        return handController;
    }
}
