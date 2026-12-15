package org.itson.mvc;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;
import org.itson.domaincomponent.enums.Orientation;
import org.itson.domaincomponent.enums.Side;
import org.itson.game.PlayerProfile;
import org.itson.mvc.Pool.PoolComponent;
import org.itson.mvc.board.BoardComponent;
import org.itson.mvc.player.HandComponent;
import org.itson.mvc.player.PlayerInfoComponent;
import org.itson.mvc.tile.TileComponent;

/**
 * Smoke test headless de las fachadas MVC (Tile, Board, Hand, PlayerInfo y
 * Pool): render a BufferedImage y eventos de raton despachados en el EDT.
 */
public class MvcComponentsSmokeSelfTest {

    private static int passed = 0;
    private static int failed = 0;

    private interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        run("entorno headless activo", () -> {
            check(GraphicsEnvironment.isHeadless(), "El test debe correr con -Djava.awt.headless=true");
        });
        run("TileComponent: render, seleccion y clic con MouseEvent", MvcComponentsSmokeSelfTest::testTileComponent);
        run("BoardComponent: tablero con fichas, render y clics de extremo", MvcComponentsSmokeSelfTest::testBoardComponent);
        run("HandComponent: fichas reales, render, clic y setInputEnabled(false)", MvcComponentsSmokeSelfTest::testHandComponent);
        run("PlayerInfoComponent: estados y render", MvcComponentsSmokeSelfTest::testPlayerInfoComponent);
        run("PoolComponent: contador, habilitacion, clic y render", MvcComponentsSmokeSelfTest::testPoolComponent);

        if (failed > 0) {
            System.err.println("FALLARON " + failed + " de " + (passed + failed) + " pruebas.");
            System.exit(1);
        }
        System.out.println("OK: " + passed + " pruebas");
    }

    private static void run(String name, TestCase test) {
        try {
            runOnEdt(name, test);
            passed++;
            System.out.println("[OK] " + name);
        } catch (Throwable t) {
            failed++;
            System.err.println("[FALLO] " + name + ": " + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    private static void runOnEdt(String name, TestCase test) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            test.run();
            return;
        }
        AtomicReference<Throwable> error = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                test.run();
            } catch (Throwable t) {
                error.set(t);
            }
        });
        Throwable t = error.get();
        if (t != null) {
            if (t instanceof Exception ex) {
                throw ex;
            }
            if (t instanceof Error err) {
                throw err;
            }
            throw new RuntimeException(t);
        }
    }

    // ------------------------------------------------------------------
    // Aserciones y utilidades
    // ------------------------------------------------------------------
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void eq(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " (esperado: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void eqInt(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " (esperado: " + expected + ", actual: " + actual + ")");
        }
    }

    private static Tile tile(int id, int a, int b) {
        return new Tile(id, new FaceTile(Side.TOP, a), new FaceTile(Side.BOTTOM, b), Orientation.VERTICAL);
    }

    private static void click(Component target, int x, int y, boolean left) {
        int modifiers = left ? InputEvent.BUTTON1_DOWN_MASK : InputEvent.BUTTON3_DOWN_MASK;
        int button = left ? MouseEvent.BUTTON1 : MouseEvent.BUTTON3;
        MouseEvent event = new MouseEvent(target, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(),
                modifiers, x, y, 1, false, button);
        target.dispatchEvent(event);
    }

    private static void layoutTree(Component component) {
        if (component instanceof Container container) {
            container.doLayout();
            for (Component child : container.getComponents()) {
                layoutTree(child);
            }
        }
    }

    private static BufferedImage render(Component component, int width, int height) {
        component.setSize(width, height);
        layoutTree(component);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            g.setColor(new Color(0, 0, 0, 0));
            g.fillRect(0, 0, width, height);
            component.paint(g);
        } catch (Throwable t) {
            throw new AssertionError("Error al renderizar " + component.getClass().getName() + ": " + t, t);
        } finally {
            g.dispose();
        }
        int visible = 0;
        for (int yy = 0; yy < height; yy++) {
            for (int xx = 0; xx < width; xx++) {
                if ((image.getRGB(xx, yy) >>> 24) != 0) {
                    visible++;
                }
            }
        }
        check(visible > 0, "El render de " + component.getClass().getSimpleName() + " no dibujo pixeles");
        return image;
    }

    // ------------------------------------------------------------------
    // TileComponent
    // ------------------------------------------------------------------
    private static void testTileComponent() throws Exception {
        Tile tile = tile(1, 3, 5);
        TileComponent comp = new TileComponent(tile);
        check(comp.getTile() == tile, "getTile devuelve la ficha");
        check(comp.getTileModel() != null && comp.getTileView() != null && comp.getTileController() != null,
                "Model/View/Controller expuestos");
        check(comp.getTileView().getModel() == comp.getTileModel(), "TileView usa el TileModel");
        check(comp.getTileModel().getTile() == tile, "TileModel guarda la ficha");
        eqInt(3, comp.getTileModel().getFirstValue(), "getFirstValue");
        eqInt(5, comp.getTileModel().getSecondValue(), "getSecondValue");

        Dimension verticalPref = comp.getTileView().getPreferredSize();
        check(verticalPref.width > 0 && verticalPref.height > 0, "preferred size valido");
        check(verticalPref.height > verticalPref.width, "preferred vertical 56x92");
        comp.setVertical(false);
        Dimension horizontalPref = comp.getTileView().getPreferredSize();
        check(horizontalPref.width > horizontalPref.height, "preferred horizontal 92x56");
        comp.setVertical(true);

        comp.setSelected(true);
        check(comp.isSelected() && comp.getTileModel().isSelected(), "setSelected(true)");
        comp.setPlayable(true);
        check(comp.getTileModel().isPlayable(), "setPlayable(true)");
        comp.setFaceDown(false);
        check(!comp.getTileModel().isFaceDown(), "setFaceDown(false)");
        comp.refresh();

        render(comp.getTileView(), 56, 92);
        comp.setVertical(false);
        render(comp.getTileView(), 92, 56);
        comp.setVertical(true);

        AtomicReference<Tile> clicked = new AtomicReference<>();
        int[] clicks = new int[1];
        comp.setOnClickListener(t -> {
            clicked.set(t);
            clicks[0]++;
        });
        click(comp.getTileView(), 10, 10, true);
        eqInt(1, clicks[0], "Clic izquierdo notifica al listener");
        check(clicked.get() == tile, "Listener recibe la ficha del componente");

        click(comp.getTileView(), 10, 10, false);
        eqInt(1, clicks[0], "Clic derecho no notifica");

        comp.setFaceDown(true);
        render(comp.getTileView(), 56, 92);
        click(comp.getTileView(), 10, 10, true);
        eqInt(1, clicks[0], "Clic con ficha boca abajo no notifica");
        comp.setFaceDown(false);
        click(comp.getTileView(), 10, 10, true);
        eqInt(2, clicks[0], "Tras volver boca arriba el clic notifica de nuevo");
        comp.setSelected(false);
        check(!comp.isSelected(), "setSelected(false)");
        comp.refresh();
    }

    // ------------------------------------------------------------------
    // BoardComponent
    // ------------------------------------------------------------------
    private static void testBoardComponent() throws Exception {
        Board board = Board.getInstance();
        board.clear();
        try {
            board.addTileBeginning(tile(11, 3, 1));
            board.addTileEnd(tile(12, 1, 4)); // cadena 3|1 - 1|4, extremos 3 y 4
            eqInt(2, board.getTiles().size(), "Tablero de prueba con 2 fichas");

            BoardComponent comp = new BoardComponent();
            check(comp.getBoardModel() != null && comp.getBoardView() != null && comp.getBoardController() != null,
                    "Model/View/Controller expuestos");
            check(comp.getBoardView().getModel() == comp.getBoardModel(), "BoardView usa el BoardModel");
            comp.setBoard(board);
            check(comp.getBoardModel().getBoard() == board, "setBoard actualiza el modelo");
            eqInt(2, comp.getBoardModel().getTiles().size(), "getTiles refleja el tablero");
            comp.refresh();

            List<BoardSide> captured = new ArrayList<>();
            comp.setOnSideClickListener(captured::add);

            // Solo izquierda valida: 3|5 cabe en extremo 3, no en 4
            Tile soloIzq = tile(13, 3, 5);
            check(comp.getBoardModel().canPlaceLeft(soloIzq) && !comp.getBoardModel().canPlaceRight(soloIzq),
                    "3|5 solo cabe a la izquierda");
            comp.setSelectedTile(soloIzq);
            check(comp.getBoardModel().getSelectedTile() == soloIzq, "setSelectedTile actualiza modelo");
            render(comp.getBoardView(), 880, 420);
            click(comp.getBoardView(), 700, 200, true);
            eqInt(1, captured.size(), "Clic en tablero emite un lado");
            eq(BoardSide.LEFT, captured.get(0), "Solo izquierda valida emite LEFT aunque se haga clic a la derecha");

            // Solo derecha valida: 4|6
            Tile soloDer = tile(14, 4, 6);
            check(comp.getBoardModel().canPlaceRight(soloDer) && !comp.getBoardModel().canPlaceLeft(soloDer),
                    "4|6 solo cabe a la derecha");
            comp.setSelectedTile(soloDer);
            render(comp.getBoardView(), 880, 420);
            click(comp.getBoardView(), 100, 200, true);
            eqInt(2, captured.size(), "Segundo clic emite lado");
            eq(BoardSide.RIGHT, captured.get(1), "Solo derecha valida emite RIGHT aunque se haga clic a la izquierda");

            // Ambas validas: extremos iguales 2 y 2 con cadena 2|1 - 1|2
            board.clear();
            board.addTileBeginning(tile(15, 2, 1));
            board.addTileEnd(tile(16, 1, 2));
            comp.setBoard(board);
            Tile ambas = tile(17, 2, 6);
            check(comp.getBoardModel().canPlaceLeft(ambas) && comp.getBoardModel().canPlaceRight(ambas),
                    "2|6 cabe en ambos extremos");
            comp.setSelectedTile(ambas);
            render(comp.getBoardView(), 880, 420);
            click(comp.getBoardView(), 100, 200, true);
            eqInt(3, captured.size(), "Clic mitad izquierda emite");
            eq(BoardSide.LEFT, captured.get(2), "Ambas validas: mitad izquierda -> LEFT");
            click(comp.getBoardView(), 700, 200, true);
            eqInt(4, captured.size(), "Clic mitad derecha emite");
            eq(BoardSide.RIGHT, captured.get(3), "Ambas validas: mitad derecha -> RIGHT");

            // Input deshabilitado no emite
            comp.setInputEnabled(false);
            click(comp.getBoardView(), 100, 200, true);
            click(comp.getBoardView(), 700, 200, true);
            eqInt(4, captured.size(), "inputEnabled=false no emite lados");
            comp.setInputEnabled(true);

            // Tablero vacio emite RIGHT en cualquier mitad
            board.clear();
            comp.setBoard(board);
            comp.setSelectedTile(tile(18, 5, 5));
            render(comp.getBoardView(), 880, 420);
            click(comp.getBoardView(), 100, 200, true);
            eqInt(5, captured.size(), "Tablero vacio emite");
            eq(BoardSide.RIGHT, captured.get(4), "Tablero vacio -> RIGHT");
            comp.setSelectedTile(null);
            render(comp.getBoardView(), 880, 420);
        } finally {
            board.clear();
        }
    }

    // ------------------------------------------------------------------
    // HandComponent
    // ------------------------------------------------------------------
    private static void testHandComponent() throws Exception {
        PlayerProfile profile = new PlayerProfile("Ana", "El_Gallo");
        HandComponent comp = new HandComponent();
        check(comp.getHandModel() != null && comp.getHandView() != null && comp.getHandController() != null,
                "Model/View/Controller expuestos");
        check(comp.getHandView().getModel() == comp.getHandModel(), "HandView usa el HandModel");

        comp.setPlayerName("Ana");
        comp.setAvatarPath(profile.getAvatarResourcePath());
        comp.setTurnIndicator(true);
        comp.setInputEnabled(true);
        eq("Ana", comp.getHandModel().getPlayerName(), "setPlayerName actualiza modelo");
        eq(profile.getAvatarResourcePath(), comp.getHandModel().getAvatarPath(), "setAvatarPath actualiza modelo");
        check(comp.getHandModel().isTurnIndicator(), "setTurnIndicator actualiza modelo");

        List<Tile> tiles = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            tiles.add(tile(30 + i, i % 7, (i + 2) % 7));
        }
        comp.setTiles(tiles);
        eqInt(7, comp.getTiles().size(), "setTiles guarda 7 fichas");
        eqInt(7, comp.getHandModel().getTiles().size(), "HandModel con 7 fichas");
        eqInt(7, comp.getHandView().getTileComponents().size(), "HandView crea 7 TileComponent");
        eqInt(7, comp.getHandView().getTileViews().size(), "HandView expone 7 TileView");
        render(comp.getHandView(), 1000, 170);

        AtomicReference<Tile> selected = new AtomicReference<>();
        int[] clicks = new int[1];
        comp.setOnTileSelectedListener(t -> {
            selected.set(t);
            clicks[0]++;
        });
        List<TileComponent> tileComponents = comp.getHandView().getTileComponents();
        TileComponent first = tileComponents.get(0);
        click(first.getTileView(), 10, 10, true);
        eqInt(1, clicks[0], "Clic en TileView de la mano notifica al listener");
        check(selected.get() == tiles.get(0), "Listener recibe la ficha clicada");
        check(comp.getHandModel().getSelectedTile() == tiles.get(0), "Modelo actualiza ficha seleccionada");
        check(comp.getHandView().getTileComponents().get(0).isSelected(), "TileComponent marcado como seleccionado");

        // Input deshabilitado ignora clics
        comp.setInputEnabled(false);
        TileComponent second = comp.getHandView().getTileComponents().get(1);
        click(second.getTileView(), 10, 10, true);
        eqInt(1, clicks[0], "setInputEnabled(false) ignora el clic");
        check(comp.getHandModel().getSelectedTile() == tiles.get(0),
                "La seleccion no cambia con input deshabilitado");
        render(comp.getHandView(), 1000, 170);

        // Rehabilitar y hacer clic en otra ficha
        comp.setInputEnabled(true);
        TileComponent third = comp.getHandView().getTileComponents().get(2);
        click(third.getTileView(), 10, 10, true);
        eqInt(2, clicks[0], "Al rehabilitar input el clic notifica");
        check(selected.get() == tiles.get(2), "Listener recibe la nueva ficha");
        check(comp.getHandModel().getSelectedTile() == tiles.get(2), "Modelo actualiza nueva seleccion");

        comp.setSelectedTile(tiles.get(4));
        check(comp.getHandModel().getSelectedTile() == tiles.get(4), "setSelectedTile actualiza modelo");
        render(comp.getHandView(), 1000, 170);

        // Clic derecho ignorado
        click(comp.getHandView().getTileComponents().get(0).getTileView(), 10, 10, false);
        eqInt(2, clicks[0], "Clic derecho en la mano no notifica");
    }

    // ------------------------------------------------------------------
    // PlayerInfoComponent
    // ------------------------------------------------------------------
    private static void testPlayerInfoComponent() throws Exception {
        PlayerProfile profile = new PlayerProfile("Luis", "El_sol");
        PlayerInfoComponent comp = new PlayerInfoComponent(profile);
        check(comp.getProfile() == profile, "getProfile");
        check(comp.getPlayerInfoModel() != null && comp.getPlayerInfoPanel() != null
                && comp.getPlayerInfoController() != null, "Model/View/Controller expuestos");
        check(comp.getPlayerInfoModel().getProfile() == profile, "Modelo con el perfil");
        check(comp.getPlayerInfoPanel().getModel() == comp.getPlayerInfoModel(), "Panel usa el modelo");

        render(comp.getPlayerInfoPanel(), 204, 96);

        comp.setTileCount(7);
        eqInt(7, comp.getPlayerInfoModel().getTileCount(), "setTileCount");
        comp.setActiveTurn(true);
        check(comp.getPlayerInfoModel().isActiveTurn(), "setActiveTurn(true)");
        comp.setPoints(15);
        eq(Integer.valueOf(15), comp.getPlayerInfoModel().getPoints(), "setPoints(15)");
        render(comp.getPlayerInfoPanel(), 204, 96);

        comp.setPoints(null);
        check(comp.getPlayerInfoModel().getPoints() == null, "setPoints(null)");
        comp.setActiveTurn(false);
        check(!comp.getPlayerInfoModel().isActiveTurn(), "setActiveTurn(false)");
        comp.setWinner(true);
        check(comp.getPlayerInfoModel().isWinner(), "setWinner(true)");
        render(comp.getPlayerInfoPanel(), 204, 96);

        comp.setWinner(false);
        check(!comp.getPlayerInfoModel().isWinner(), "setWinner(false)");
        comp.setTileCount(0);
        eqInt(0, comp.getPlayerInfoModel().getTileCount(), "setTileCount(0)");
        comp.refresh();
        render(comp.getPlayerInfoPanel(), 204, 96);
    }

    // ------------------------------------------------------------------
    // PoolComponent
    // ------------------------------------------------------------------
    private static void testPoolComponent() throws Exception {
        PoolComponent comp = new PoolComponent();
        check(comp.getPoolModel() != null && comp.getPoolView() != null && comp.getPoolController() != null,
                "Model/View/Controller expuestos");
        check(comp.getPoolView().getModel() == comp.getPoolModel(), "PoolView usa el PoolModel");

        comp.setRemainingCount(14);
        eqInt(14, comp.getRemainingCount(), "setRemainingCount actualiza fachada");
        eqInt(14, comp.getPoolModel().getRemainingCount(), "setRemainingCount actualiza modelo");
        eqInt(14, comp.getPoolView().getModel().getRemainingCount(), "La vista lee el modelo");

        int[] draws = new int[1];
        comp.setOnDrawListener(() -> draws[0]++);
        comp.setDrawEnabled(false);
        check(!comp.isDrawEnabled(), "setDrawEnabled(false)");
        click(comp.getPoolView(), 50, 50, true);
        eqInt(0, draws[0], "Con drawEnabled=false el clic no dispara el listener");
        render(comp.getPoolView(), 170, 220);

        comp.setDrawEnabled(true);
        check(comp.isDrawEnabled(), "setDrawEnabled(true)");
        render(comp.getPoolView(), 170, 220);
        click(comp.getPoolView(), 50, 50, true);
        eqInt(1, draws[0], "Clic izquierdo con drawEnabled dispara el listener");
        click(comp.getPoolView(), 50, 50, false);
        eqInt(1, draws[0], "Clic derecho no dispara el listener");

        comp.setRemainingCount(0);
        eqInt(0, comp.getRemainingCount(), "setRemainingCount(0)");
        comp.refresh();
        render(comp.getPoolView(), 170, 220);
        click(comp.getPoolView(), 50, 50, true);
        eqInt(2, draws[0], "Listener sigue activo mientras drawEnabled=true");
        comp.setDrawEnabled(false);
        comp.refresh();
        render(comp.getPoolView(), 170, 220);
    }
}
