package org.itson.mvc.Lobby;

import java.util.List;
import org.itson.game.LobbySetup;
import org.itson.game.PlayerProfile;

/**
 * Modelo (sin Swing) de la configuracion del lobby: cantidad de jugadores y
 * avatar del jugador 1. Construye los perfiles usando LobbySetup.
 */
public class LobbyModel {

    public static final int MIN_PLAYERS = LobbySetup.MIN_PLAYERS;
    public static final int MAX_PLAYERS = LobbySetup.MAX_PLAYERS;
    public static final int DEFAULT_PLAYER_COUNT = 4;

    private int playerCount;
    private String firstAvatarKey;

    public LobbyModel() {
        this(DEFAULT_PLAYER_COUNT, null);
    }

    public LobbyModel(int playerCount, String firstAvatarKey) {
        setFirstAvatarKey(firstAvatarKey);
        setPlayerCount(playerCount);
    }

    public int getPlayerCount() {
        return playerCount;
    }

    /**
     * @throws IllegalArgumentException si playerCount no esta entre 2 y 4.
     */
    public void setPlayerCount(int playerCount) {
        if (playerCount < MIN_PLAYERS || playerCount > MAX_PLAYERS) {
            throw new IllegalArgumentException("La cantidad de jugadores debe estar entre "
                    + MIN_PLAYERS + " y " + MAX_PLAYERS + " (recibido: " + playerCount + ")");
        }
        this.playerCount = playerCount;
    }

    public String getFirstAvatarKey() {
        return firstAvatarKey;
    }

    /**
     * Normaliza la clave: null o desconocida cae al primer avatar disponible.
     */
    public void setFirstAvatarKey(String firstAvatarKey) {
        this.firstAvatarKey = LobbySetup.normalizeAvatarKey(firstAvatarKey);
    }

    public List<PlayerProfile> buildProfiles() {
        return LobbySetup.buildProfiles(firstAvatarKey, playerCount);
    }

    public String describePlayers() {
        return LobbySetup.describePlayers(buildProfiles());
    }

    public int getTilesPerPlayer() {
        return LobbySetup.TILES_PER_PLAYER;
    }
}
