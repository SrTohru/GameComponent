package org.itson.game;

import org.itson.enums.ImagesSourcers;

/**
 * Perfil visible de un jugador local (nombre y avatar elegido).
 */
public class PlayerProfile {

    private final String name;
    private final String avatarKey;

    public PlayerProfile(String avatarKey) {
        this(avatarKey, avatarKey);
    }

    public PlayerProfile(String name, String avatarKey) {
        this.name = name;
        this.avatarKey = avatarKey;
    }

    public String getName() {
        return name;
    }

    public String getAvatarKey() {
        return avatarKey;
    }

    public String getAvatarResourcePath() {
        return ImagesSourcers.getAvatarResourcePath(avatarKey);
    }
}
