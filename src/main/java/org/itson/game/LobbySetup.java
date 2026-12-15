package org.itson.game;

import java.util.ArrayList;
import java.util.List;
import org.itson.enums.ImagesSourcers;

/**
 * Logica pura (sin Swing) para configurar la partida desde el lobby:
 * cantidad de jugadores y perfiles con avatares distintos.
 */
public final class LobbySetup {

    public static final int MIN_PLAYERS = 2;
    public static final int MAX_PLAYERS = 4;
    public static final int TILES_PER_PLAYER = 7;

    private LobbySetup() {
    }

    /**
     * Devuelve las claves de avatar disponibles en el orden estable de {@link ImagesSourcers}.
     */
    public static List<String> availableAvatars() {
        List<String> keys = new ArrayList<>();
        for (String key : ImagesSourcers.getAvatarKeys()) {
            if (key != null && !key.isEmpty() && !keys.contains(key)) {
                keys.add(key);
            }
        }
        return keys;
    }

    /**
     * Si la clave es null o desconocida devuelve el primer avatar disponible.
     */
    public static String normalizeAvatarKey(String avatarKey) {
        List<String> keys = availableAvatars();
        if (avatarKey != null && keys.contains(avatarKey)) {
            return avatarKey;
        }
        return keys.get(0);
    }

    /**
     * Construye los perfiles de la partida: el jugador 1 usa el avatar indicado
     * (normalizado) y los demas reciben avatares distintos en orden estable.
     *
     * @throws IllegalArgumentException si playerCount no esta entre 2 y 4.
     */
    public static List<PlayerProfile> buildProfiles(String firstAvatarKey, int playerCount) {
        if (playerCount < MIN_PLAYERS || playerCount > MAX_PLAYERS) {
            throw new IllegalArgumentException("La cantidad de jugadores debe estar entre "
                    + MIN_PLAYERS + " y " + MAX_PLAYERS + " (recibido: " + playerCount + ")");
        }
        List<String> keys = availableAvatars();
        if (keys.size() < playerCount) {
            throw new IllegalStateException("No hay suficientes avatares disponibles (" + keys.size()
                    + ") para " + playerCount + " jugadores");
        }
        String first = normalizeAvatarKey(firstAvatarKey);
        List<PlayerProfile> profiles = new ArrayList<>(playerCount);
        profiles.add(new PlayerProfile(first, first));
        for (String key : keys) {
            if (profiles.size() == playerCount) {
                break;
            }
            if (key.equals(first)) {
                continue;
            }
            profiles.add(new PlayerProfile(key, key));
        }
        return profiles;
    }

    /**
     * Texto para mostrar la lista de jugadores en el lobby.
     */
    public static String describePlayers(List<PlayerProfile> profiles) {
        if (profiles == null || profiles.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < profiles.size(); i++) {
            PlayerProfile profile = profiles.get(i);
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(i + 1).append(". ").append(profile.getName());
            if (i == 0) {
                sb.append(" (Tú)");
            }
        }
        return sb.toString();
    }
}
