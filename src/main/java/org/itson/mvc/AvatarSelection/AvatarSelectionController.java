package org.itson.mvc.AvatarSelection;

import org.itson.game.GameSession;
import org.itson.screens.frmAvatarSelection;
import org.itson.screens.frmHome;

/**
 * Controlador de la pantalla de seleccion de avatar del jugador 1.
 */
public class AvatarSelectionController {

    private final frmAvatarSelection view;
    private final AvatarSelectionModel model;

    public AvatarSelectionController(frmAvatarSelection view, AvatarSelectionModel model) {
        this.view = view;
        this.model = model;
    }

    public AvatarSelectionModel getModel() {
        return model;
    }

    /**
     * Recupera la seleccion previa guardada en GameSession y actualiza la vista.
     */
    public void syncFromSession() {
        model.syncFromKey(GameSession.getInstance().getSelectedAvatarKey());
        refreshView();
    }

    /**
     * El usuario pulsa un avatar: actualiza el modelo, GameSession y la vista.
     */
    public void onAvatarSelected(String avatarKey) {
        if (!model.selectAvatar(avatarKey)) {
            return;
        }
        GameSession.getInstance().setSelectedAvatarKey(model.getSelectedAvatarKey());
        refreshView();
    }

    /**
     * El usuario pulsa "Ir al lobby": valida la seleccion, la guarda y pasa a frmHome.
     */
    public void onContinueRequested() {
        if (!model.hasSelection()) {
            view.showWarning("Selecciona un avatar para jugar", "Avatar no seleccionado");
            return;
        }
        GameSession.getInstance().setSelectedAvatarKey(model.getSelectedAvatarKey());
        view.setVisible(false);
        frmHome home = frmHome.getInstance();
        home.setLocationRelativeTo(null);
        home.setVisible(true);
    }

    private void refreshView() {
        view.showSelection(model.getSelectedAvatarKey());
    }
}
