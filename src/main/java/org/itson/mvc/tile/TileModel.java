package org.itson.mvc.tile;

import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Tile;

/**
 * Modelo MVC de una ficha de domino: solo estado, sin dependencias de Swing.
 */
public class TileModel {

    private final Tile tile;
    private boolean faceDown;
    private boolean selected;
    private boolean playable;
    private boolean vertical = true;

    public TileModel(Tile tile) {
        this.tile = tile;
    }

    public Tile getTile() {
        return tile;
    }

    public boolean isFaceDown() {
        return faceDown;
    }

    public void setFaceDown(boolean faceDown) {
        this.faceDown = faceDown;
    }

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
    }

    public boolean isPlayable() {
        return playable;
    }

    public void setPlayable(boolean playable) {
        this.playable = playable;
    }

    public boolean isVertical() {
        return vertical;
    }

    public void setVertical(boolean vertical) {
        this.vertical = vertical;
    }

    /**
     * Valor de la primera cara de la ficha (0 por defecto si no hay ficha o cara).
     */
    public int getFirstValue() {
        FaceTile first = tile == null ? null : tile.getFirstFace();
        return first == null ? 0 : first.getValue();
    }

    /**
     * Valor de la segunda cara de la ficha (0 por defecto si no hay ficha o cara).
     */
    public int getSecondValue() {
        FaceTile second = tile == null ? null : tile.getSecondFace();
        return second == null ? 0 : second.getValue();
    }
}
