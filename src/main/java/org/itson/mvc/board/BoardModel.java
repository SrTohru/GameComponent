package org.itson.mvc.board;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.Tile;

/**
 * Modelo de la vista del tablero: guarda el tablero de dominio, la ficha
 * seleccionada y si la entrada esta habilitada. Sin dependencias de Swing.
 */
public class BoardModel {

    private Board board;
    private Tile selectedTile;
    private boolean inputEnabled = true;

    public BoardModel() {
    }

    public BoardModel(Board board) {
        this.board = board;
    }

    public Board getBoard() {
        return board;
    }

    public void setBoard(Board board) {
        this.board = board;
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

    /**
     * Copia ordenada (izquierda -&gt; derecha) de las fichas del tablero.
     * Devuelve una lista vacia si no hay tablero o esta vacio.
     */
    public List<Tile> getTiles() {
        if (board == null || board.getTiles() == null || board.getTiles().isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(new ArrayList<>(board.getTiles()));
    }

    public boolean isEmpty() {
        return board == null || board.isEmpty();
    }

    public int getLeftEndValue() {
        return board == null ? -1 : board.getLeftEndValue();
    }

    public int getRightEndValue() {
        return board == null ? -1 : board.getRightEndValue();
    }

    /**
     * Delega en {@link Board#canPlaceLeft(Tile)}; false si no hay tablero.
     */
    public boolean canPlaceLeft(Tile tile) {
        return board != null && board.canPlaceLeft(tile);
    }

    /**
     * Delega en {@link Board#canPlaceRight(Tile)}; false si no hay tablero.
     */
    public boolean canPlaceRight(Tile tile) {
        return board != null && board.canPlaceRight(tile);
    }
}
