package org.itson.mvc.AvatarSelection;

import java.util.List;
import org.itson.game.LobbySetup;

/**
 * Modelo (sin Swing) de la seleccion de avatar del jugador 1.
 */
public class AvatarSelectionModel {

    private String selectedAvatarKey;

    public AvatarSelectionModel() {
        this(null);
    }

    public AvatarSelectionModel(String initialKey) {
        syncFromKey(initialKey);
    }

    /**
     * Selecciona un avatar si la clave existe entre los avatares disponibles.
     *
     * @return true si la seleccion cambio; false si la clave es invalida.
     */
    public boolean selectAvatar(String avatarKey) {
        if (avatarKey == null || !getAvailableAvatars().contains(avatarKey)) {
            return false;
        }
        selectedAvatarKey = avatarKey;
        return true;
    }

    /**
     * Sincroniza el modelo con una clave externa (p. ej. GameSession).
     * Si la clave es null o desconocida la seleccion queda vacia.
     */
    public void syncFromKey(String avatarKey) {
        if (avatarKey != null && getAvailableAvatars().contains(avatarKey)) {
            selectedAvatarKey = avatarKey;
        } else {
            selectedAvatarKey = null;
        }
    }

    public void clearSelection() {
        selectedAvatarKey = null;
    }

    public String getSelectedAvatarKey() {
        return selectedAvatarKey;
    }

    public boolean hasSelection() {
        return selectedAvatarKey != null;
    }

    public List<String> getAvailableAvatars() {
        return LobbySetup.availableAvatars();
    }
}
