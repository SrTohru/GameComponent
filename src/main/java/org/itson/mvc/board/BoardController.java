package org.itson.mvc.board;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;

/**
 * Controlador del tablero: escucha los clics de la vista, valida el estado en
 * el modelo, calcula el extremo elegido y notifica al listener.
 */
public class BoardController extends MouseAdapter {

    private final BoardModel model;
    private final BoardView view;
    private Consumer<BoardSide> onSideClickListener;

    public BoardController(BoardModel model, BoardView view) {
        if (model == null) {
            throw new IllegalArgumentException("El modelo del tablero no puede ser nulo.");
        }
        if (view == null) {
            throw new IllegalArgumentException("La vista del tablero no puede ser nula.");
        }
        this.model = model;
        this.view = view;
        this.view.addMouseListener(this);
    }

    public BoardModel getModel() {
        return model;
    }

    public BoardView getView() {
        return view;
    }

    public void setOnSideClickListener(Consumer<BoardSide> onSideClickListener) {
        this.onSideClickListener = onSideClickListener;
    }

    public Consumer<BoardSide> getOnSideClickListener() {
        return onSideClickListener;
    }

    /**
     * Calcula el extremo que corresponde a un clic en la coordenada
     * {@code clickX} del panel de ancho {@code panelWidth}.
     *
     * <ul>
     *   <li>Tablero vacio: RIGHT.</li>
     *   <li>Solo la izquierda es valida: LEFT.</li>
     *   <li>Solo la derecha es valida: RIGHT.</li>
     *   <li>Ambas validas o ninguna: mitad izquierda/derecha del panel.</li>
     * </ul>
     */
    public BoardSide resolveSide(int clickX, int panelWidth) {
        Board board = model.getBoard();
        Tile selected = model.getSelectedTile();
        if (board == null) {
            return clickX < panelWidth / 2 ? BoardSide.LEFT : BoardSide.RIGHT;
        }
        if (board.isEmpty()) {
            return BoardSide.RIGHT;
        }
        boolean canLeft = selected != null && model.canPlaceLeft(selected);
        boolean canRight = selected != null && model.canPlaceRight(selected);
        if (canLeft && !canRight) {
            return BoardSide.LEFT;
        }
        if (canRight && !canLeft) {
            return BoardSide.RIGHT;
        }
        return clickX < panelWidth / 2 ? BoardSide.LEFT : BoardSide.RIGHT;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        if (e == null || !isLeftClick(e)) {
            return;
        }
        Board board = model.getBoard();
        Tile selected = model.getSelectedTile();
        Consumer<BoardSide> listener = this.onSideClickListener;
        if (!model.isInputEnabled() || board == null || selected == null || listener == null) {
            return;
        }
        listener.accept(resolveSide(e.getX(), resolvePanelWidth(e)));
    }

    private int resolvePanelWidth(MouseEvent e) {
        int width = view.getWidth();
        if (width <= 0 && e.getComponent() != null) {
            width = e.getComponent().getWidth();
        }
        if (width <= 0) {
            width = view.getPreferredSize() == null ? 0 : view.getPreferredSize().width;
        }
        return width;
    }

    private static boolean isLeftClick(MouseEvent e) {
        return SwingUtilities.isLeftMouseButton(e) || e.getButton() == MouseEvent.BUTTON1;
    }
}
