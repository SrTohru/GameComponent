package org.itson.mvc.board;

import java.util.function.Consumer;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;

/**
 * Fachada del componente tablero: construye y expone Model, View y Controller.
 */
public class BoardComponent {

    private final BoardModel boardModel;
    private final BoardView boardView;
    private final BoardController boardController;

    public BoardComponent() {
        this.boardModel = new BoardModel();
        this.boardView = new BoardView(boardModel);
        this.boardController = new BoardController(boardModel, boardView);
    }

    public void setBoard(Board board) {
        boardModel.setBoard(board);
        boardView.refresh();
    }

    public void refresh() {
        boardView.refresh();
    }

    public void setSelectedTile(Tile tile) {
        boardModel.setSelectedTile(tile);
        boardView.refresh();
    }

    public void setInputEnabled(boolean enabled) {
        boardModel.setInputEnabled(enabled);
        boardView.refresh();
    }

    public void setOnSideClickListener(Consumer<BoardSide> listener) {
        boardController.setOnSideClickListener(listener);
    }

    public BoardModel getBoardModel() {
        return boardModel;
    }

    public BoardView getBoardView() {
        return boardView;
    }

    public BoardController getBoardController() {
        return boardController;
    }
}
