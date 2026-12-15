package org.itson.mvc.player;

import org.itson.game.PlayerProfile;

/**
 * Estado de la tarjeta de un jugador. Sin dependencias de Swing.
 */
public class PlayerInfoModel {

    private final PlayerProfile profile;
    private int tileCount;
    private boolean activeTurn;
    private Integer points;
    private boolean winner;

    public PlayerInfoModel(PlayerProfile profile) {
        this.profile = profile;
    }

    public PlayerProfile getProfile() {
        return profile;
    }

    /** Nombre visible del jugador (nunca null ni vacio). */
    public String getDisplayName() {
        if (profile == null || profile.getName() == null || profile.getName().isBlank()) {
            return "Jugador";
        }
        return profile.getName();
    }

    /** Ruta classpath del avatar del perfil (null si no hay perfil). */
    public String getAvatarResourcePath() {
        return profile == null ? null : profile.getAvatarResourcePath();
    }

    public int getTileCount() {
        return tileCount;
    }

    public void setTileCount(int tileCount) {
        this.tileCount = Math.max(0, tileCount);
    }

    public boolean isActiveTurn() {
        return activeTurn;
    }

    public void setActiveTurn(boolean activeTurn) {
        this.activeTurn = activeTurn;
    }

    /** Puntos a mostrar; null significa mostrar el contador de fichas. */
    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public boolean isWinner() {
        return winner;
    }

    public void setWinner(boolean winner) {
        this.winner = winner;
    }
}
