package org.itson.mvc.board;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;
import org.itson.enums.ImagesSourcers;

/**
 * Vista del tablero (esqueleto inicial; la feature match-board la completa).
 */
public class BoardView extends JPanel {

    private Board board;
    private Tile selectedTile;
    private Consumer<BoardSide> onSideClickListener;
    private boolean inputEnabled = true;

    public BoardView() {
        setPreferredSize(new Dimension(880, 420));
        setOpaque(false);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!inputEnabled || !SwingUtilities.isLeftMouseButton(e) || board == null || selectedTile == null
                        || onSideClickListener == null) {
                    return;
                }
                BoardSide side;
                if (board.isEmpty()) {
                    side = BoardSide.RIGHT;
                } else {
                    boolean left = board.canPlaceLeft(selectedTile);
                    boolean right = board.canPlaceRight(selectedTile);
                    if (left && !right) {
                        side = BoardSide.LEFT;
                    } else if (right && !left) {
                        side = BoardSide.RIGHT;
                    } else {
                        side = e.getX() < getWidth() / 2 ? BoardSide.LEFT : BoardSide.RIGHT;
                    }
                }
                onSideClickListener.accept(side);
            }
        });
    }

    public void setBoard(Board board) {
        this.board = board;
        repaint();
    }

    public void refresh() {
        repaint();
    }

    public void setSelectedTile(Tile tile) {
        this.selectedTile = tile;
        repaint();
    }

    public void setOnSideClickListener(Consumer<BoardSide> listener) {
        this.onSideClickListener = listener;
    }

    public void setInputEnabled(boolean enabled) {
        this.inputEnabled = enabled;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Image bg = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_BOARD());
        if (bg != null) {
            g2.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
        } else {
            g2.setColor(new Color(0x2E6B4F));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        }
        g2.setColor(Color.WHITE);
        g2.drawString("Tablero (" + (board == null ? 0 : board.getTiles().size()) + " fichas)", 14, 22);
        g2.dispose();
    }
}
