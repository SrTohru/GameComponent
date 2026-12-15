package org.itson.game;

import java.util.ArrayList;
import java.util.List;
import org.itson.enums.ImagesSourcers;

/**
 * Configuracion compartida entre pantallas: avatar elegido, perfiles de jugadores y fichas a repartir.
 */
public class GameSession {

    private static GameSession instance;

    private String selectedAvatarKey = "El_Gallo";
    private List<PlayerProfile> profiles = new ArrayList<>();
    private int tilesPerPlayer = 7;

    private GameSession() {
    }

    public static synchronized GameSession getInstance() {
        if (instance == null) {
            instance = new GameSession();
        }
        return instance;
    }

    public String getSelectedAvatarKey() {
        return selectedAvatarKey;
    }

    public void setSelectedAvatarKey(String selectedAvatarKey) {
        this.selectedAvatarKey = selectedAvatarKey;
    }

    public List<PlayerProfile> getProfiles() {
        return profiles;
    }

    public void setProfiles(List<PlayerProfile> profiles) {
        this.profiles = profiles == null ? new ArrayList<>() : new ArrayList<>(profiles);
    }

    public int getPlayerCount() {
        return profiles.size();
    }

    public int getTilesPerPlayer() {
        return tilesPerPlayer;
    }

    public void setTilesPerPlayer(int tilesPerPlayer) {
        this.tilesPerPlayer = tilesPerPlayer;
    }

    public List<String> getAllAvatarKeys() {
        List<String> keys = new ArrayList<>();
        for (String key : ImagesSourcers.getAvatarKeys()) {
            keys.add(key);
        }
        return keys;
    }

    public void reset() {
        selectedAvatarKey = "El_Gallo";
        profiles = new ArrayList<>();
        tilesPerPlayer = 7;
    }
}
