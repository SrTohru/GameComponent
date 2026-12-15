package org.itson.mvc.player;

import java.util.Objects;

/**
 * Controlador de la tarjeta de jugador: actualiza el modelo y refresca la vista.
 */
public class PlayerInfoController {

    private final PlayerInfoModel model;
    private final PlayerInfoPanel view;

    public PlayerInfoController(PlayerInfoModel model, PlayerInfoPanel view) {
        this.model = Objects.requireNonNull(model, "model no puede ser null");
        this.view = Objects.requireNonNull(view, "view no puede ser null");
        this.view.refresh();
    }

    public void setTileCount(int count) {
        model.setTileCount(count);
        view.refresh();
    }

    public void setActiveTurn(boolean active) {
        model.setActiveTurn(active);
        view.refresh();
    }

    public void setPoints(Integer points) {
        model.setPoints(points);
        view.refresh();
    }

    public void setWinner(boolean winner) {
        model.setWinner(winner);
        view.refresh();
    }

    public void refresh() {
        view.refresh();
    }

    public PlayerInfoModel getModel() {
        return model;
    }

    public PlayerInfoPanel getView() {
        return view;
    }
}
