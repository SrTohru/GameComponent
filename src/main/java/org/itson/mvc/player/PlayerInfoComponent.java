package org.itson.mvc.player;

import org.itson.game.PlayerProfile;

/**
 * Fachada MVC de la tarjeta de jugador: coordina PlayerInfoModel,
 * PlayerInfoPanel y PlayerInfoController.
 */
public class PlayerInfoComponent {

    private final PlayerInfoModel playerInfoModel;
    private final PlayerInfoPanel playerInfoPanel;
    private final PlayerInfoController playerInfoController;

    public PlayerInfoComponent(PlayerProfile profile) {
        this.playerInfoModel = new PlayerInfoModel(profile);
        this.playerInfoPanel = new PlayerInfoPanel(playerInfoModel);
        this.playerInfoController = new PlayerInfoController(playerInfoModel, playerInfoPanel);
    }

    public PlayerProfile getProfile() {
        return playerInfoModel.getProfile();
    }

    public void setTileCount(int count) {
        playerInfoController.setTileCount(count);
    }

    public void setActiveTurn(boolean active) {
        playerInfoController.setActiveTurn(active);
    }

    public void setPoints(Integer points) {
        playerInfoController.setPoints(points);
    }

    public void setWinner(boolean winner) {
        playerInfoController.setWinner(winner);
    }

    public void refresh() {
        playerInfoController.refresh();
    }

    public PlayerInfoPanel getPlayerInfoPanel() {
        return playerInfoPanel;
    }

    public PlayerInfoModel getPlayerInfoModel() {
        return playerInfoModel;
    }

    public PlayerInfoController getPlayerInfoController() {
        return playerInfoController;
    }
}
