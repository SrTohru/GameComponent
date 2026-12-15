package org.itson.mvc.AvatarSelection;

import org.itson.game.GameSession;
import org.itson.screens.frmAvatarSelection;
import org.itson.screens.frmHome;
import org.itson.screens.frmLobby;

/**
 * Controlador de la pantalla de inicio (frmHome): muestra el avatar elegido y
 * navega al lobby o de vuelta a la seleccion de avatar.
 */
public class HomeController {

    private final frmHome view;
    private final AvatarSelectionModel avatarModel;

    public HomeController(frmHome view, AvatarSelectionModel avatarModel) {
        this.view = view;
        this.avatarModel = avatarModel;
    }

    public AvatarSelectionModel getAvatarModel() {
        return avatarModel;
    }

    /**
     * Sincroniza la vista previa con el avatar guardado en GameSession.
     */
    public void refreshFromSession() {
        avatarModel.syncFromKey(GameSession.getInstance().getSelectedAvatarKey());
        String key = avatarModel.getSelectedAvatarKey();
        if (key != null) {
            view.showSelectedAvatar(key);
        } else {
            view.showNoAvatar();
        }
    }

    /**
     * Boton unirse: refresca el lobby y lo muestra.
     */
    public void onJoinRequested() {
        frmLobby lobby = frmLobby.getInstance();
        view.setVisible(false);
        lobby.refreshPlayers();
        lobby.setLocationRelativeTo(null);
        lobby.setVisible(true);
    }

    /**
     * Boton regresar: oculta home y muestra la seleccion de avatar.
     */
    public void onBackRequested() {
        view.setVisible(false);
        frmAvatarSelection selection = frmAvatarSelection.getInstance();
        selection.setLocationRelativeTo(null);
        selection.setVisible(true);
    }
}
