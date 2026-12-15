package org.itson.mvc.Lobby;

import java.util.List;
import org.itson.game.GameSession;
import org.itson.game.PlayerProfile;
import org.itson.screens.frmHome;
import org.itson.screens.frmLobby;
import org.itson.screens.frmMatch;

/**
 * Controlador del lobby: sincroniza LobbyModel con la vista frmLobby y
 * guarda la configuracion en GameSession antes de iniciar la partida.
 */
public class LobbyController {

    private final frmLobby view;
    private final LobbyModel model;

    public LobbyController(frmLobby view) {
        this(view, new LobbyModel());
    }

    public LobbyController(frmLobby view, LobbyModel model) {
        this.view = view;
        this.model = model;
    }

    public LobbyModel getModel() {
        return model;
    }

    /**
     * Sincroniza el modelo con el avatar elegido en GameSession y la cantidad
     * visible en la vista, y refresca la lista de jugadores.
     */
    public void refresh() {
        model.setFirstAvatarKey(GameSession.getInstance().getSelectedAvatarKey());
        try {
            model.setPlayerCount(view.getSelectedPlayerCount());
        } catch (IllegalArgumentException ex) {
            // La vista siempre ofrece 2..4; si no, se restaura el valor del modelo.
        }
        view.setSelectedPlayerCount(model.getPlayerCount());
        updatePlayerList();
    }

    /**
     * Cambia la cantidad de jugadores en el modelo y actualiza la lista.
     */
    public void onPlayerCountChanged(int playerCount) {
        try {
            model.setPlayerCount(playerCount);
        } catch (IllegalArgumentException ex) {
            view.showMessage("Jugadores", ex.getMessage());
            view.setSelectedPlayerCount(model.getPlayerCount());
            return;
        }
        updatePlayerList();
    }

    /**
     * Valida los perfiles, los guarda en GameSession y abre la partida.
     */
    public void onReadyRequested() {
        model.setFirstAvatarKey(GameSession.getInstance().getSelectedAvatarKey());
        List<PlayerProfile> profiles;
        try {
            profiles = model.buildProfiles();
        } catch (RuntimeException ex) {
            view.showMessage("Lobby", "No se pudo iniciar la partida: " + ex.getMessage());
            return;
        }
        GameSession session = GameSession.getInstance();
        session.setProfiles(profiles);
        session.setTilesPerPlayer(model.getTilesPerPlayer());
        view.setVisible(false);
        frmMatch match = frmMatch.getInstance();
        match.startNewMatch();
        match.setLocationRelativeTo(null);
        match.setVisible(true);
    }

    /**
     * Vuelve a la pantalla de inicio.
     */
    public void onBackRequested() {
        view.setVisible(false);
        frmHome home = frmHome.getInstance();
        home.setLocationRelativeTo(null);
        home.setVisible(true);
    }

    private void updatePlayerList() {
        try {
            view.setPlayerListText(model.describePlayers());
        } catch (RuntimeException ex) {
            view.setPlayerListText("");
            view.showMessage("Jugadores", "No se pudo cargar la lista de jugadores: " + ex.getMessage());
        }
    }
}
