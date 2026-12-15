package org.itson.mvc.player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.itson.domaincomponent.domain.Tile;

/**
 * Estado de la mano del jugador en turno. Sin dependencias de Swing.
 */
public class HandModel {

    private String playerName = "";
    private String avatarPath;
    private List<Tile> tiles = new ArrayList<>();
    private Tile selectedTile;
    private boolean inputEnabled = true;
    private boolean turnIndicator;

    public HandModel() {
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName == null ? "" : playerName.trim();
    }

    public String getAvatarPath() {
        return avatarPath;
    }

    public void setAvatarPath(String avatarPath) {
        this.avatarPath = avatarPath;
    }

    /** Copia no modificable de las fichas actuales. */
    public List<Tile> getTiles() {
        return Collections.unmodifiableList(new ArrayList<>(tiles));
    }

    /** Reemplaza la mano y limpia la seleccion. */
    public void setTiles(List<Tile> tiles) {
        List<Tile> copy = new ArrayList<>();
        if (tiles != null) {
            for (Tile tile : tiles) {
                if (tile != null) {
                    copy.add(tile);
                }
            }
        }
        this.tiles = copy;
        this.selectedTile = null;
    }

    public Tile getSelectedTile() {
        return selectedTile;
    }

    public void setSelectedTile(Tile selectedTile) {
        this.selectedTile = selectedTile;
    }

    public boolean isInputEnabled() {
        return inputEnabled;
    }

    public void setInputEnabled(boolean inputEnabled) {
        this.inputEnabled = inputEnabled;
    }

    public boolean isTurnIndicator() {
        return turnIndicator;
    }

    public void setTurnIndicator(boolean turnIndicator) {
        this.turnIndicator = turnIndicator;
    }
}
