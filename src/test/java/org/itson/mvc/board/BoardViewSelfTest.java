package org.itson.mvc.board;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;
import org.itson.domaincomponent.enums.Orientation;
import org.itson.domaincomponent.enums.Side;

/**
 * Pruebas de auto-verificacion del componente tablero (sin JUnit).
 * Ejecutable headless con -Djava.awt.headless=true.
 * Salida esperada: "OK: N pruebas" y codigo de salida 0.
 */
public class BoardViewSelfTest {

    private static final int W = 880;
    private static final int H = 420;

    private static int passed = 0;
    private static int failed = 0;

    private interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        run("BoardModel: estado inicial, setters y sin Swing", BoardViewSelfTest::testModeloEstado);
        run("BoardModel: getTiles y helpers canPlaceLeft/Right", BoardViewSelfTest::testModeloHelpers);
        run("BoardView: modelo, tamano preferido y sin listeners propios", BoardViewSelfTest::testVistaSinListeners);
        run("BoardView: render de tablero vacio (sin/con seleccion, input deshabilitado)", BoardViewSelfTest::testRenderVacio);
        run("BoardView: render con fichas y seleccion (izq, der, ambas, ninguna)", BoardViewSelfTest::testRenderConFichas);
        run("BoardView: render cadena larga (13 y 28 fichas) y layout valido", BoardViewSelfTest::testRenderCadenaLarga);
        run("BoardView: layout de fila unica en paneles y cantidades (matriz)", BoardViewSelfTest::testLayoutFilaUnicaMatriz);
        run("BoardView: regresion 28 fichas en fila unica con extremos visibles", BoardViewSelfTest::testRegresion28Fichas);
        run("BoardView: render 28 fichas con seleccion usa verde en el extremo jugable", BoardViewSelfTest::testRender28SeleccionVerde);
        run("BoardView: ghostValues orienta la cara que conecta", BoardViewSelfTest::testGhostValues);
        run("BoardController: resolveSide con tablero vacio", BoardViewSelfTest::testResolveSideVacio);
        run("BoardController: resolveSide con un solo extremo valido", BoardViewSelfTest::testResolveSideUnExtremo);
        run("BoardController: resolveSide con ambas o ninguna (mitades y limite)", BoardViewSelfTest::testResolveSideMitades);
        run("BoardComponent: fachada, getters, registro del controller y render", BoardViewSelfTest::testFachada);
        run("Clic (EDT): tablero vacio emite RIGHT en cualquier mitad", BoardViewSelfTest::testClicVacio);
        run("Clic (EDT): solo extremo izquierdo valido emite LEFT", BoardViewSelfTest::testClicSoloIzquierda);
        run("Clic (EDT): solo extremo derecho valido emite RIGHT", BoardViewSelfTest::testClicSoloDerecha);
        run("Clic (EDT): ambas validas decide la mitad del panel", BoardViewSelfTest::testClicAmbas);
        run("Clic (EDT): ninguna valida emite igualmente por mitad", BoardViewSelfTest::testClicNinguna);
        run("Clic (EDT): inputEnabled=false no emite nada", BoardViewSelfTest::testClicInputDeshabilitado);
        run("Clic (EDT): sin ficha, sin listener, clic derecho o sin tablero no emite", BoardViewSelfTest::testClicIgnorado);

        if (failed > 0) {
            System.err.println("FALLARON " + failed + " de " + (passed + failed) + " pruebas.");
            System.exit(1);
        }
        System.out.println("OK: " + passed + " pruebas");
    }

    private static void run(String name, TestCase test) {
        try {
            test.run();
            passed++;
            System.out.println("[OK] " + name);
        } catch (Throwable t) {
            failed++;
            System.err.println("[FALLO] " + name + ": " + t.getMessage());
            t.printStackTrace(System.err);
        }
    }

    // ------------------------------------------------------------------
    // Aserciones propias
    // ------------------------------------------------------------------
    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void eq(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(message + " (esperado: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void eqInt(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " (esperado: " + expected + ", actual: " + actual + ")");
        }
    }

    // ------------------------------------------------------------------
    // Utilidades de prueba
    // ------------------------------------------------------------------
    private static Tile tile(int id, int a, int b) {
        return new Tile(id, new FaceTile(Side.TOP, a), new FaceTile(Side.BOTTOM, b), Orientation.VERTICAL);
    }

    /**
     * Deja en el tablero la cadena [2|6] [6|6] [6|3] [3|5]:
     * extremo izquierdo abierto = 2, extremo derecho abierto = 5.
     */
    private static void buildBaseChain(Board board) throws Exception {
        board.clear();
        board.addTileEnd(tile(1, 6, 6));
        board.addTileEnd(tile(2, 6, 3));
        board.addTileEnd(tile(3, 3, 5));
        board.addTileBeginning(tile(4, 6, 2));
    }

    /**
     * Cadena de {@code count} fichas validas con ids unicos; el extremo
     * izquierdo queda en 0 y el derecho en (count - 1) % 7.
     */
    private static void buildLongChain(Board board, int count) throws Exception {
        board.clear();
        board.addTileEnd(tile(1000, 0, 0));
        int rightEnd = 0;
        for (int i = 1; i < count; i++) {
            int next = (rightEnd + 1) % 7;
            board.addTileEnd(tile(1000 + i, rightEnd, next));
            rightEnd = next;
        }
    }

    private static BufferedImage render(JComponent view, int width, int height) {
        view.setSize(width, height);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            view.paint(g);
        } finally {
            g.dispose();
        }
        return image;
    }

    private static int countOpaque(BufferedImage img) {
        int count = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if (((img.getRGB(x, y) >>> 24) & 0xFF) > 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int countDistinctColors(BufferedImage img) {
        Set<Integer> colors = new HashSet<>();
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                colors.add(img.getRGB(x, y));
            }
        }
        return colors.size();
    }

    private static int countGreenish(BufferedImage img) {
        int count = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                if (g >= 90 && g > r + 20 && g > b + 10) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int countStrongRed(BufferedImage img) {
        int count = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                if (r >= 150 && g <= 80 && b <= 90 && r > g + 80) {
                    count++;
                }
            }
        }
        return count;
    }

    private static void assertPainted(BufferedImage img, int width, int height, String context) {
        int opaque = countOpaque(img);
        check(opaque > width * height * 9 / 10, context + ": se esperaban pixeles pintados en casi todo el panel (opacos=" + opaque + ")");
        check(countDistinctColors(img) > 40, context + ": la imagen deberia tener variedad de colores");
    }

    private static final int MAX_TILE_W = 76;
    private static final int MAX_TILE_H = 38;
    private static final int MIN_TILE_H = 12;
    private static final int BOTTOM_BAND = 38;

    private static void assertLayoutValid(int width, int height, int count) {
        BoardView.Layout layout = BoardView.computeLayout(width, height, count);
        String ctx = width + "x" + height + " con " + count + " fichas";
        eqInt(count, layout.tileCount, ctx + ": tileCount");
        check(layout.tileW > 0 && layout.tileW <= MAX_TILE_W,
                ctx + ": ancho de ficha dentro de limites (" + layout.tileW + ")");
        check(layout.tileH >= MIN_TILE_H && layout.tileH <= MAX_TILE_H,
                ctx + ": alto de ficha dentro de limites (" + layout.tileH + ")");
        if (width >= 880 && count == 28) {
            check(layout.tileW >= 24, ctx + ": 28 fichas a 880 deben conservar ancho legible (" + layout.tileW + ")");
        }
        if (width >= 600) {
            check(layout.tileW >= 12, ctx + ": ancho minimo razonable en panel normal (" + layout.tileW + ")");
        }
        check(layout.gapX >= 1, ctx + ": gap horizontal >= 1 px (" + layout.gapX + ")");
        check(layout.chainArea != null, ctx + ": chainArea definida");
        check(layout.chainArea.y + layout.chainArea.height <= height - BOTTOM_BAND,
                ctx + ": el area util debe quedar fuera de la banda de mensaje");

        List<Rectangle> rects = new ArrayList<>();
        int firstY = -1;
        int prevRight = -1;
        for (int i = 0; i < count; i++) {
            Rectangle r = layout.tileBounds(i);
            check(r.width == layout.tileW && r.height == layout.tileH, ctx + ": dimensiones de ficha[" + i + "]");
            if (i == 0) {
                firstY = r.y;
            } else {
                check(r.y == firstY, ctx + ": todas las fichas deben estar en la misma fila (y=" + r.y + ", esperado " + firstY + ")");
                check(r.x > rects.get(i - 1).x, ctx + ": x estrictamente creciente en orden de indice");
                check(r.x >= prevRight + layout.gapX,
                        ctx + ": ficha[" + i + "] debe ir a la derecha con gap (x=" + r.x + ", prevRight=" + prevRight + ")");
            }
            check(r.x >= 0 && r.x + r.width <= width && r.y >= 0 && r.y + r.height <= height - BOTTOM_BAND,
                    ctx + ": ficha[" + i + "] fuera del area util del panel: " + r);
            check(r.x >= layout.chainArea.x && r.x + r.width <= layout.chainArea.x + layout.chainArea.width
                    && r.y >= layout.chainArea.y && r.y + r.height <= layout.chainArea.y + layout.chainArea.height,
                    ctx + ": ficha[" + i + "] fuera de chainArea: " + r);
            for (Rectangle prev : rects) {
                check(!r.intersects(prev), ctx + ": ficha[" + i + "] se solapa con " + prev + ": " + r);
            }
            rects.add(r);
            prevRight = r.x + r.width;
        }

        Rectangle first = rects.get(0);
        Rectangle last = rects.get(count - 1);

        // Centrado horizontal y vertical de la cadena en el area util
        int leftSpace = first.x - layout.chainArea.x;
        int rightSpace = (layout.chainArea.x + layout.chainArea.width) - (last.x + last.width);
        check(Math.abs(leftSpace - rightSpace) <= 2,
                ctx + ": cadena centrada horizontalmente (izq=" + leftSpace + ", der=" + rightSpace + ")");
        double chainCenterY = first.y + first.height / 2.0;
        double areaCenterY = layout.chainArea.y + layout.chainArea.height / 2.0;
        check(Math.abs(chainCenterY - areaCenterY) <= 2.0,
                ctx + ": cadena centrada verticalmente (cadena=" + chainCenterY + ", area=" + areaCenterY + ")");

        // Zonas de extremo: fuera de la cadena, dentro del panel y sin solaparse con fichas
        Rectangle leftZone = layout.leftZoneBounds();
        Rectangle rightZone = layout.rightZoneBounds();
        check(leftZone != null && rightZone != null, ctx + ": zonas de extremo definidas");
        check(leftZone.x + leftZone.width <= first.x,
                ctx + ": zona izquierda debe quedar a la izquierda de la primera ficha (zone=" + leftZone + ", first=" + first + ")");
        check(rightZone.x >= last.x + last.width,
                ctx + ": zona derecha debe quedar a la derecha de la ultima ficha (zone=" + rightZone + ", last=" + last + ")");
        check(leftZone.x >= 0 && leftZone.width > 0 && rightZone.x + rightZone.width <= width && rightZone.width > 0,
                ctx + ": zonas dentro del panel horizontalmente");
        check(leftZone.y >= 0 && leftZone.y + leftZone.height <= height - BOTTOM_BAND
                && rightZone.y >= 0 && rightZone.y + rightZone.height <= height - BOTTOM_BAND,
                ctx + ": zonas dentro del area util verticalmente");
        check(leftZone.x + leftZone.width / 2 < width / 2 && rightZone.x + rightZone.width / 2 >= width / 2,
                ctx + ": zonas en sus mitades izquierda/derecha");
        for (Rectangle r : rects) {
            check(!leftZone.intersects(r), ctx + ": zona izquierda se solapa con ficha " + r);
            check(!rightZone.intersects(r), ctx + ": zona derecha se solapa con ficha " + r);
        }
    }

    private static int countGreenishIn(BufferedImage img, Rectangle region) {
        int x0 = Math.max(0, region.x);
        int y0 = Math.max(0, region.y);
        int x1 = Math.min(img.getWidth(), region.x + region.width);
        int y1 = Math.min(img.getHeight(), region.y + region.height);
        int count = 0;
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
                int rgb = img.getRGB(x, y);
                int r = (rgb >> 16) & 0xFF;
                int g = (rgb >> 8) & 0xFF;
                int b = rgb & 0xFF;
                if (g >= 90 && g > r + 20 && g > b + 10) {
                    count++;
                }
            }
        }
        return count;
    }

    private static List<BoardSide> dispatchClick(BoardComponent component, int x, int y, int button) throws Exception {
        List<BoardSide> received = new ArrayList<>();
        component.setOnSideClickListener(received::add);
        dispatchRaw(component, x, y, button);
        return received;
    }

    private static void dispatchRaw(BoardComponent component, int x, int y, int button) throws Exception {
        JComponent view = component.getBoardView();
        view.setSize(W, H);
        int modifiers;
        if (button == MouseEvent.BUTTON1) {
            modifiers = InputEvent.BUTTON1_DOWN_MASK;
        } else if (button == MouseEvent.BUTTON2) {
            modifiers = InputEvent.BUTTON2_DOWN_MASK;
        } else {
            modifiers = InputEvent.BUTTON3_DOWN_MASK;
        }
        SwingUtilities.invokeAndWait(() -> {
            MouseEvent event = new MouseEvent(view, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(),
                    modifiers, x, y, 1, false, button);
            view.dispatchEvent(event);
        });
    }

    // ------------------------------------------------------------------
    // BoardModel
    // ------------------------------------------------------------------
    private static void testModeloEstado() {
        BoardModel model = new BoardModel();
        check(model.getBoard() == null, "getBoard inicial debe ser null");
        check(model.getSelectedTile() == null, "getSelectedTile inicial debe ser null");
        check(model.isInputEnabled(), "inputEnabled debe ser true por defecto");
        check(model.getTiles().isEmpty(), "getTiles sin tablero debe estar vacio");
        check(model.isEmpty(), "isEmpty sin tablero debe ser true");
        eqInt(-1, model.getLeftEndValue(), "extremo izquierdo sin tablero");
        eqInt(-1, model.getRightEndValue(), "extremo derecho sin tablero");
        check(!model.canPlaceLeft(tile(1, 1, 2)), "canPlaceLeft sin tablero debe ser false");
        check(!model.canPlaceRight(tile(1, 1, 2)), "canPlaceRight sin tablero debe ser false");

        Board board = Board.getInstance();
        board.clear();
        model.setBoard(board);
        check(model.getBoard() == board, "setBoard/getBoard");
        check(model.isEmpty(), "tablero recien limpiado debe estar vacio");

        Tile selected = tile(2, 3, 4);
        model.setSelectedTile(selected);
        check(model.getSelectedTile() == selected, "setSelectedTile/getSelectedTile");
        model.setSelectedTile(null);
        check(model.getSelectedTile() == null, "setSelectedTile(null) limpia la seleccion");

        model.setInputEnabled(false);
        check(!model.isInputEnabled(), "setInputEnabled(false)");
        model.setInputEnabled(true);
        check(model.isInputEnabled(), "setInputEnabled(true)");

        // BoardModel no debe exponer ni usar tipos Swing en su API publica
        for (java.lang.reflect.Method m : BoardModel.class.getDeclaredMethods()) {
            check(!m.getReturnType().getName().startsWith("javax.swing"),
                    "BoardModel no debe devolver tipos Swing: " + m.getName());
        }
    }

    private static void testModeloHelpers() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardModel model = new BoardModel(board);

        List<Tile> tiles = model.getTiles();
        eqInt(4, tiles.size(), "getTiles cantidad");
        eq(board.getTiles().get(0), tiles.get(0), "getTiles respeta orden (primera)");
        eq(board.getTiles().get(3), tiles.get(3), "getTiles respeta orden (ultima)");
        eq("2|6", tiles.get(0).toString(), "primera ficha tras addTileBeginning");
        eq("3|5", tiles.get(3).toString(), "ultima ficha de la cadena");
        check(!model.isEmpty(), "tablero con fichas no esta vacio");
        eqInt(2, model.getLeftEndValue(), "valor abierto izquierdo");
        eqInt(5, model.getRightEndValue(), "valor abierto derecho");

        Tile soloIzquierda = tile(20, 2, 4);
        Tile soloDerecha = tile(21, 5, 1);
        Tile ambas = tile(22, 2, 5);
        Tile ninguna = tile(23, 4, 4);

        check(model.canPlaceLeft(soloIzquierda), "canPlaceLeft true para ficha con 2");
        check(!model.canPlaceRight(soloIzquierda), "canPlaceRight false para ficha 2|4");
        check(!model.canPlaceLeft(soloDerecha), "canPlaceLeft false para ficha 5|1");
        check(model.canPlaceRight(soloDerecha), "canPlaceRight true para ficha con 5");
        check(model.canPlaceLeft(ambas) && model.canPlaceRight(ambas), "ficha 2|5 cabe en ambos");
        check(!model.canPlaceLeft(ninguna) && !model.canPlaceRight(ninguna), "ficha 4|4 no cabe en ningun lado");
        check(!model.canPlaceLeft(null), "canPlaceLeft(null) debe ser false");
        check(!model.canPlaceRight(null), "canPlaceRight(null) debe ser false");
    }

    // ------------------------------------------------------------------
    // BoardView (render)
    // ------------------------------------------------------------------
    private static void testVistaSinListeners() {
        Board board = Board.getInstance();
        board.clear();
        BoardModel model = new BoardModel(board);
        BoardView view = new BoardView(model);
        check(view.getModel() == model, "getModel debe devolver el modelo inyectado");
        eq(new Dimension(880, 420), view.getPreferredSize(), "tamano preferido 880x420");
        check(!view.isOpaque(), "la vista debe ser no opaca para dejar ver el fondo del marco");
        eqInt(0, view.getMouseListeners().length, "BoardView no debe registrar listeners de raton por si misma");
        view.refresh();
    }

    private static void testRenderVacio() {
        Board board = Board.getInstance();
        board.clear();
        BoardModel model = new BoardModel(board);
        BoardView view = new BoardView(model);

        BufferedImage empty = render(view, W, H);
        assertPainted(empty, W, H, "vacio sin seleccion");
        int greenEmpty = countGreenish(empty);

        Tile selected = tile(30, 4, 4);
        model.setSelectedTile(selected);
        BufferedImage withSelection = render(view, W, H);
        assertPainted(withSelection, W, H, "vacio con seleccion");
        int greenSelected = countGreenish(withSelection);
        check(greenSelected > greenEmpty + 100,
                "con ficha seleccionada en tablero vacio deben resaltarse ambos extremos en verde (verde=" + greenSelected + ", neutro=" + greenEmpty + ")");

        model.setSelectedTile(null);
        model.setInputEnabled(false);
        BufferedImage disabled = render(view, W, H);
        assertPainted(disabled, W, H, "vacio con input deshabilitado");
        eq(0, ((java.awt.image.BufferedImage) disabled).getRGB(1, 1) >>> 24, "las esquinas redondeadas deben quedar transparentes");
    }

    private static void testRenderConFichas() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardModel model = new BoardModel(board);
        BoardView view = new BoardView(model);

        BufferedImage neutral = render(view, W, H);
        assertPainted(neutral, W, H, "cadena neutral");
        int greenNeutral = countGreenish(neutral);
        int redNeutral = countStrongRed(neutral);

        // Solo derecha: 5|1 (extremos abiertos 2 y 5)
        Tile rightOnly = tile(40, 5, 1);
        model.setSelectedTile(rightOnly);
        BufferedImage rightImg = render(view, W, H);
        assertPainted(rightImg, W, H, "seleccion 5|1 (solo derecha)");
        check(countGreenish(rightImg) > greenNeutral + 100, "5|1 debe resaltar el extremo derecho en verde");
        eq("5|1", rightOnly.toString(), "el render no debe mutar la ficha seleccionada");
        eq(Orientation.VERTICAL, rightOnly.getOrientation(), "el render no debe cambiar la orientacion de la ficha");

        // Solo izquierda: 2|4
        model.setSelectedTile(tile(41, 2, 4));
        BufferedImage leftImg = render(view, W, H);
        assertPainted(leftImg, W, H, "seleccion 2|4 (solo izquierda)");
        check(countGreenish(leftImg) > greenNeutral + 100, "2|4 debe resaltar el extremo izquierdo en verde");

        // Ambas: 2|5
        model.setSelectedTile(tile(42, 2, 5));
        BufferedImage bothImg = render(view, W, H);
        assertPainted(bothImg, W, H, "seleccion 2|5 (ambas)");
        check(countGreenish(bothImg) > countGreenish(rightImg), "2|5 debe resaltar ambos extremos (mas verde que uno solo)");
        check(countStrongRed(bothImg) < redNeutral + 100, "2|5 no debe mostrar aviso rojo de ficha invalida");

        // Ninguna: 4|4 -> aviso "Esta ficha no cabe en el tablero"
        model.setSelectedTile(tile(43, 4, 4));
        BufferedImage noneImg = render(view, W, H);
        assertPainted(noneImg, W, H, "seleccion 4|4 (ninguna)");
        int redNone = countStrongRed(noneImg);
        check(redNone > redNeutral + 500, "4|4 debe mostrar el aviso rojo de que la ficha no cabe (rojo=" + redNone + ", neutro=" + redNeutral + ")");

        // Input deshabilitado no debe romper el pintado
        model.setInputEnabled(false);
        assertPainted(render(view, W, H), W, H, "cadena con input deshabilitado");
    }

    private static void testRenderCadenaLarga() throws Exception {
        Board board = Board.getInstance();
        BoardModel model = new BoardModel(board);
        BoardView view = new BoardView(model);

        buildLongChain(board, 13);
        int left = board.getLeftEndValue();
        int right = board.getRightEndValue();
        model.setSelectedTile(tile(600, left, right));
        assertPainted(render(view, W, H), W, H, "13 fichas con seleccion");
        eqInt(13, board.getTiles().size(), "cadena de 13 fichas");

        buildLongChain(board, 28);
        left = board.getLeftEndValue();
        right = board.getRightEndValue();
        model.setSelectedTile(tile(601, left, right));
        BufferedImage img28 = render(view, W, H);
        assertPainted(img28, W, H, "28 fichas con seleccion");
        model.setSelectedTile(null);
        assertPainted(render(view, W, H), W, H, "28 fichas neutral");
        eqInt(28, board.getTiles().size(), "cadena de 28 fichas");

        // Layout valido en varios tamanos y cantidades
        for (int n : new int[]{1, 2, 7, 8, 9, 13, 16, 17, 24, 25, 28}) {
            assertLayoutValid(W, H, n);
        }
        assertLayoutValid(640, 320, 28);
        assertLayoutValid(480, 240, 28);
        assertLayoutValid(320, 180, 28);

        // Panel reducido: sigue pintando sin excepciones
        model.setSelectedTile(tile(602, left, right));
        BufferedImage small = render(view, 480, 240);
        check(countOpaque(small) > 480 * 240 * 9 / 10, "panel 480x240 debe quedar pintado");
        check(countDistinctColors(small) > 40, "panel 480x240 debe tener variedad de colores");
    }

    private static void testLayoutFilaUnicaMatriz() {
        int[][] paneles = {{880, 420}, {880, 430}, {630, 300}};
        int[] cantidades = {1, 2, 4, 10, 13, 20, 28};
        for (int[] panel : paneles) {
            for (int n : cantidades) {
                assertLayoutValid(panel[0], panel[1], n);
            }
        }
        // 28 fichas a 880 de ancho: cabe con ancho legible y sin solapes
        for (int h : new int[]{420, 430}) {
            BoardView.Layout layout = BoardView.computeLayout(880, h, 28);
            check(layout.tileW >= 24, "28 fichas a 880x" + h + " deben tener tileW >= 24 (tileW=" + layout.tileW + ")");
            check(layout.tileH <= MAX_TILE_H, "28 fichas a 880x" + h + ": tileH maximo");
            Rectangle first = layout.tileBounds(0);
            Rectangle last = layout.tileBounds(27);
            check(last.x + last.width <= 880, "28 fichas a 880x" + h + " deben caber en el ancho");
            check(first.y + first.height <= h - BOTTOM_BAND, "28 fichas a 880x" + h + " fuera de la banda de mensaje");
        }
        // 28 fichas en 630x300: todo dentro del panel y sin solapes
        BoardView.Layout small = BoardView.computeLayout(630, 300, 28);
        Rectangle lastSmall = small.tileBounds(27);
        Rectangle rightZone = small.rightZoneBounds();
        check(lastSmall.x + lastSmall.width <= 630 && rightZone.x + rightZone.width <= 630,
                "630x300 con 28 fichas: cadena y zona derecha dentro del panel");
        check(small.tileW >= 12, "630x300 con 28 fichas: tileW minimo razonable (" + small.tileW + ")");
    }

    private static void testRegresion28Fichas() throws Exception {
        BoardView.Layout layout = BoardView.computeLayout(880, 420, 28);
        eqInt(28, layout.tileCount, "28 fichas en el layout");
        check(layout.tileW >= 24 && layout.tileW <= MAX_TILE_W, "tileW legible para 28 fichas (" + layout.tileW + ")");
        check(layout.tileH <= MAX_TILE_H, "tileH maximo para 28 fichas");

        List<Rectangle> rects = new ArrayList<>();
        int y = -1;
        int prevRight = -1;
        for (int i = 0; i < 28; i++) {
            Rectangle r = layout.tileBounds(i);
            eqInt(layout.tileW, r.width, "ficha[" + i + "] ancho");
            eqInt(layout.tileH, r.height, "ficha[" + i + "] alto");
            if (i == 0) {
                y = r.y;
            } else {
                eqInt(y, r.y, "ficha[" + i + "] debe compartir la misma y (una sola fila)");
                check(r.x >= prevRight + 1, "ficha[" + i + "] debe estar a la derecha sin solaparse (x=" + r.x + ", prevRight=" + prevRight + ")");
            }
            check(r.x >= 0 && r.x + r.width <= 880, "ficha[" + i + "] dentro del ancho");
            check(r.y >= 0 && r.y + r.height <= 420 - BOTTOM_BAND, "ficha[" + i + "] fuera de la banda de mensaje");
            for (Rectangle prev : rects) {
                check(!r.intersects(prev), "ficha[" + i + "] no debe solaparse con " + prev);
            }
            rects.add(r);
            prevRight = r.x + r.width;
        }
        eqInt(28, rects.size(), "28 rectangulos de ficha");

        // Extremos visibles: zonas fuera de la cadena y dentro del panel
        Rectangle first = rects.get(0);
        Rectangle last = rects.get(27);
        Rectangle leftZone = layout.leftZoneBounds();
        Rectangle rightZone = layout.rightZoneBounds();
        check(leftZone.x + leftZone.width <= first.x, "zona izquierda visible fuera de la cadena");
        check(rightZone.x >= last.x + last.width, "zona derecha visible fuera de la cadena");
        check(leftZone.x >= 0 && rightZone.x + rightZone.width <= 880, "zonas de extremo dentro del panel");
        int leftSpace = first.x;
        int rightSpace = 880 - (last.x + last.width);
        check(Math.abs(leftSpace - rightSpace) <= 2, "cadena de 28 centrada horizontalmente");

        // La cadena real de dominio tambien se renderiza completa en una fila
        Board board = Board.getInstance();
        buildLongChain(board, 28);
        eqInt(28, board.getTiles().size(), "cadena de dominio con 28 fichas");
        BoardModel model = new BoardModel(board);
        BoardView view = new BoardView(model);
        BufferedImage neutral = render(view, 880, 420);
        assertPainted(neutral, 880, 420, "regresion 28 fichas neutral");
    }

    private static void testRender28SeleccionVerde() throws Exception {
        Board board = Board.getInstance();
        buildLongChain(board, 28);
        int left = board.getLeftEndValue();   // 0
        int right = board.getRightEndValue(); // 6
        BoardModel model = new BoardModel(board);
        BoardView view = new BoardView(model);
        BoardView.Layout layout = BoardView.computeLayout(880, 420, 28);
        Rectangle leftZone = layout.leftZoneBounds();
        Rectangle rightZone = layout.rightZoneBounds();

        model.setSelectedTile(null);
        BufferedImage neutral = render(view, 880, 420);
        assertPainted(neutral, 880, 420, "28 fichas neutral");
        int greenNeutral = countGreenish(neutral);

        // Ficha que solo cabe a la derecha: extremo derecho verde, izquierdo rojo con X
        Tile soloDerecha = tile(610, right, 3);
        check(!model.canPlaceLeft(soloDerecha) && model.canPlaceRight(soloDerecha), "ficha de prueba solo cabe a la derecha");
        model.setSelectedTile(soloDerecha);
        BufferedImage rightImg = render(view, 880, 420);
        assertPainted(rightImg, 880, 420, "28 fichas con seleccion solo derecha");
        int greenRight = countGreenishIn(rightImg, rightZone);
        int greenLeft = countGreenishIn(rightImg, leftZone);
        check(greenRight >= 60, "zona derecha jugable debe tener verde visible (verde=" + greenRight + ")");
        check(greenLeft < greenRight, "zona izquierda no jugable no debe verse verde como la derecha (" + greenLeft + " vs " + greenRight + ")");
        check(countGreenish(rightImg) > greenNeutral + 60, "render 28 con seleccion derecha debe aumentar el verde");

        // Ficha que cabe en ambos extremos: ambas zonas verdes
        Tile ambas = tile(611, left, right);
        check(model.canPlaceLeft(ambas) && model.canPlaceRight(ambas), "ficha de prueba cabe en ambos extremos");
        model.setSelectedTile(ambas);
        BufferedImage bothImg = render(view, 880, 420);
        assertPainted(bothImg, 880, 420, "28 fichas con seleccion ambas");
        check(countGreenishIn(bothImg, leftZone) >= 60,
                "zona izquierda jugable debe tener verde visible (" + countGreenishIn(bothImg, leftZone) + ")");
        check(countGreenishIn(bothImg, rightZone) >= 60,
                "zona derecha jugable debe tener verde visible (" + countGreenishIn(bothImg, rightZone) + ")");

        // Ficha que no cabe en ningun extremo: ambas zonas rojas con X
        Tile ninguna = tile(612, 3, 4);
        check(!model.canPlaceLeft(ninguna) && !model.canPlaceRight(ninguna), "ficha de prueba no cabe");
        model.setSelectedTile(ninguna);
        BufferedImage noneImg = render(view, 880, 420);
        assertPainted(noneImg, 880, 420, "28 fichas con seleccion ninguna");
        check(countGreenishIn(noneImg, leftZone) < countGreenishIn(bothImg, leftZone)
                && countGreenishIn(noneImg, rightZone) < countGreenishIn(bothImg, rightZone),
                "sin extremos jugables no debe haber verde en las zonas");
        eqInt(left, board.getLeftEndValue(), "el render no cambia el extremo izquierdo");
        eqInt(right, board.getRightEndValue(), "el render no cambia el extremo derecho");
    }

    private static void testGhostValues() {
        Tile t = tile(950, 2, 5); // primera cara 2, segunda 5
        // Extremo izquierdo abierto en 5: la cara 5 (segunda) debe quedar a la derecha de la fantasma.
        int[] left = BoardView.ghostValues(t, true, 5, false);
        eqInt(2, left[0], "fantasma izquierda: cara exterior");
        eqInt(5, left[1], "fantasma izquierda: cara que conecta a la derecha");
        // Extremo derecho abierto en 2: la cara 2 (primera) debe quedar a la izquierda de la fantasma.
        int[] right = BoardView.ghostValues(t, false, 2, false);
        eqInt(2, right[0], "fantasma derecha: cara que conecta a la izquierda");
        eqInt(5, right[1], "fantasma derecha: cara exterior");
        // Tablero vacio: conserva el orden original
        int[] empty = BoardView.ghostValues(t, true, -1, true);
        eqInt(2, empty[0], "fantasma tablero vacio: primera cara");
        eqInt(5, empty[1], "fantasma tablero vacio: segunda cara");
    }

    private static void testClicEnZonasExtremo() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board); // extremos abiertos 2 y 5
        BoardComponent component = new BoardComponent();
        component.setBoard(board);
        component.setSelectedTile(tile(960, 2, 5)); // cabe en ambos

        BoardView.Layout layout4 = BoardView.computeLayout(W, H, 4);
        Rectangle lz4 = layout4.leftZoneBounds();
        Rectangle rz4 = layout4.rightZoneBounds();
        eq(BoardSide.LEFT, only(dispatchClick(component, lz4.x + lz4.width / 2, lz4.y + lz4.height / 2, MouseEvent.BUTTON1)),
                "clic en la zona izquierda dibujada emite LEFT");
        eq(BoardSide.RIGHT, only(dispatchClick(component, rz4.x + rz4.width / 2, rz4.y + rz4.height / 2, MouseEvent.BUTTON1)),
                "clic en la zona derecha dibujada emite RIGHT");

        // Cadena larga de 28: las zonas siguen en sus mitades correctas
        buildLongChain(board, 28); // extremos abiertos 0 y 6
        component.setSelectedTile(tile(961, 0, 6));
        BoardView.Layout layout28 = BoardView.computeLayout(W, H, 28);
        Rectangle lz = layout28.leftZoneBounds();
        Rectangle rz = layout28.rightZoneBounds();
        check(lz.x + lz.width / 2 < W / 2, "zona izquierda de 28 fichas en la mitad izquierda");
        check(rz.x + rz.width / 2 >= W / 2, "zona derecha de 28 fichas en la mitad derecha");
        eq(BoardSide.LEFT, only(dispatchClick(component, lz.x + lz.width / 2, lz.y + lz.height / 2, MouseEvent.BUTTON1)),
                "28 fichas: clic en zona izquierda emite LEFT");
        eq(BoardSide.RIGHT, only(dispatchClick(component, rz.x + rz.width / 2, rz.y + rz.height / 2, MouseEvent.BUTTON1)),
                "28 fichas: clic en zona derecha emite RIGHT");
    }

    // ------------------------------------------------------------------
    // BoardController.resolveSide
    // ------------------------------------------------------------------
    private static void testResolveSideVacio() {
        Board board = Board.getInstance();
        board.clear();
        BoardModel model = new BoardModel(board);
        BoardView view = new BoardView(model);
        BoardController controller = new BoardController(model, view);

        eqInt(1, view.getMouseListeners().length, "el controller debe registrarse en la vista");
        check(view.getMouseListeners()[0] == controller, "el listener registrado debe ser el controller");

        model.setSelectedTile(tile(700, 4, 4));
        eq(BoardSide.RIGHT, controller.resolveSide(0, W), "vacio: clic a la izquierda");
        eq(BoardSide.RIGHT, controller.resolveSide(W / 2, W), "vacio: clic al centro");
        eq(BoardSide.RIGHT, controller.resolveSide(W - 1, W), "vacio: clic a la derecha");
        model.setSelectedTile(null);
        eq(BoardSide.RIGHT, controller.resolveSide(10, W), "vacio sin seleccion: RIGHT");
    }

    private static void testResolveSideUnExtremo() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardModel model = new BoardModel(board);
        BoardView view = new BoardView(model);
        BoardController controller = new BoardController(model, view);

        model.setSelectedTile(tile(701, 2, 4)); // solo izquierda (extremo izq = 2)
        eq(BoardSide.LEFT, controller.resolveSide(10, W), "solo izquierda: clic izquierdo");
        eq(BoardSide.LEFT, controller.resolveSide(W / 2, W), "solo izquierda: clic centro");
        eq(BoardSide.LEFT, controller.resolveSide(W - 10, W), "solo izquierda: clic derecho");

        model.setSelectedTile(tile(702, 5, 1)); // solo derecha (extremo der = 5)
        eq(BoardSide.RIGHT, controller.resolveSide(10, W), "solo derecha: clic izquierdo");
        eq(BoardSide.RIGHT, controller.resolveSide(W / 2, W), "solo derecha: clic centro");
        eq(BoardSide.RIGHT, controller.resolveSide(W - 10, W), "solo derecha: clic derecho");
    }

    private static void testResolveSideMitades() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardModel model = new BoardModel(board);
        BoardView view = new BoardView(model);
        BoardController controller = new BoardController(model, view);

        // Ambas: 2|5
        model.setSelectedTile(tile(703, 2, 5));
        eq(BoardSide.LEFT, controller.resolveSide(0, W), "ambas: borde izquierdo");
        eq(BoardSide.LEFT, controller.resolveSide(439, W), "ambas: justo antes de la mitad");
        eq(BoardSide.RIGHT, controller.resolveSide(440, W), "ambas: justo en la mitad (no es < 440)");
        eq(BoardSide.RIGHT, controller.resolveSide(W - 1, W), "ambas: borde derecho");
        eq(BoardSide.LEFT, controller.resolveSide(439, 881), "ambas: ancho impar, antes de la mitad");

        // Ninguna: 4|4 -> emite igualmente segun la mitad
        model.setSelectedTile(tile(704, 4, 4));
        eq(BoardSide.LEFT, controller.resolveSide(0, W), "ninguna: borde izquierdo");
        eq(BoardSide.LEFT, controller.resolveSide(439, W), "ninguna: antes de la mitad");
        eq(BoardSide.RIGHT, controller.resolveSide(440, W), "ninguna: en la mitad");
        eq(BoardSide.RIGHT, controller.resolveSide(W - 1, W), "ninguna: borde derecho");
    }

    // ------------------------------------------------------------------
    // BoardComponent (fachada) y clics despachados en el EDT
    // ------------------------------------------------------------------
    private static void testFachada() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);

        BoardComponent component = new BoardComponent();
        check(component.getBoardModel() != null, "getBoardModel no nulo");
        check(component.getBoardView() != null, "getBoardView no nulo");
        check(component.getBoardController() != null, "getBoardController no nulo");
        check(component.getBoardView().getModel() == component.getBoardModel(), "la vista usa el modelo de la fachada");
        check(component.getBoardController().getModel() == component.getBoardModel(), "el controller usa el modelo de la fachada");
        check(component.getBoardController().getView() == component.getBoardView(), "el controller usa la vista de la fachada");
        eqInt(1, component.getBoardView().getMouseListeners().length, "la fachada registra el controller en la vista");
        check(component.getBoardView().getMouseListeners()[0] == component.getBoardController(), "listener registrado = controller");

        component.refresh();

        component.setBoard(board);
        check(component.getBoardModel().getBoard() == board, "setBoard delega en el modelo");
        eqInt(4, component.getBoardModel().getTiles().size(), "el modelo ve las 4 fichas de la cadena");

        Tile selected = tile(800, 5, 1);
        component.setSelectedTile(selected);
        check(component.getBoardModel().getSelectedTile() == selected, "setSelectedTile delega en el modelo");

        component.setInputEnabled(false);
        check(!component.getBoardModel().isInputEnabled(), "setInputEnabled(false) delega en el modelo");
        component.setInputEnabled(true);
        check(component.getBoardModel().isInputEnabled(), "setInputEnabled(true) delega en el modelo");

        BufferedImage img = render(component.getBoardView(), W, H);
        assertPainted(img, W, H, "render desde la fachada");
        check(countGreenish(img) > 100, "la fachada debe pintar el resaltado verde con la ficha seleccionada");

        component.setSelectedTile(null);
        check(component.getBoardModel().getSelectedTile() == null, "setSelectedTile(null) limpia la seleccion");
    }

    private static void testClicVacio() throws Exception {
        Board board = Board.getInstance();
        board.clear();
        BoardComponent component = new BoardComponent();
        component.setBoard(board);
        component.setSelectedTile(tile(900, 4, 4));

        List<BoardSide> leftClick = dispatchClick(component, 100, 210, MouseEvent.BUTTON1);
        eqInt(1, leftClick.size(), "tablero vacio: un evento por clic izquierdo");
        eq(BoardSide.RIGHT, leftClick.get(0), "tablero vacio: clic en mitad izquierda emite RIGHT");

        List<BoardSide> rightClick = dispatchClick(component, 780, 210, MouseEvent.BUTTON1);
        eqInt(1, rightClick.size(), "tablero vacio: un evento por clic derecho");
        eq(BoardSide.RIGHT, rightClick.get(0), "tablero vacio: clic en mitad derecha emite RIGHT");
    }

    private static void testClicSoloIzquierda() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardComponent component = new BoardComponent();
        component.setBoard(board);
        component.setSelectedTile(tile(901, 2, 4)); // solo izquierda

        List<BoardSide> rightHalf = dispatchClick(component, 750, 210, MouseEvent.BUTTON1);
        eqInt(1, rightHalf.size(), "solo izquierda: clic en mitad derecha");
        eq(BoardSide.LEFT, rightHalf.get(0), "solo izquierda valida emite LEFT aunque se haga clic a la derecha");

        List<BoardSide> leftHalf = dispatchClick(component, 100, 210, MouseEvent.BUTTON1);
        eqInt(1, leftHalf.size(), "solo izquierda: clic en mitad izquierda");
        eq(BoardSide.LEFT, leftHalf.get(0), "solo izquierda valida emite LEFT en la izquierda");
    }

    private static void testClicSoloDerecha() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardComponent component = new BoardComponent();
        component.setBoard(board);
        component.setSelectedTile(tile(902, 5, 1)); // solo derecha

        List<BoardSide> leftHalf = dispatchClick(component, 100, 210, MouseEvent.BUTTON1);
        eqInt(1, leftHalf.size(), "solo derecha: clic en mitad izquierda");
        eq(BoardSide.RIGHT, leftHalf.get(0), "solo derecha valida emite RIGHT aunque se haga clic a la izquierda");

        List<BoardSide> rightHalf = dispatchClick(component, 750, 210, MouseEvent.BUTTON1);
        eqInt(1, rightHalf.size(), "solo derecha: clic en mitad derecha");
        eq(BoardSide.RIGHT, rightHalf.get(0), "solo derecha valida emite RIGHT en la derecha");
    }

    private static void testClicAmbas() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardComponent component = new BoardComponent();
        component.setBoard(board);
        component.setSelectedTile(tile(903, 2, 5)); // ambas

        eq(BoardSide.LEFT, only(dispatchClick(component, 200, 210, MouseEvent.BUTTON1)), "ambas: clic en mitad izquierda");
        eq(BoardSide.RIGHT, only(dispatchClick(component, 700, 210, MouseEvent.BUTTON1)), "ambas: clic en mitad derecha");
        eq(BoardSide.LEFT, only(dispatchClick(component, 439, 210, MouseEvent.BUTTON1)), "ambas: x = W/2 - 1");
        eq(BoardSide.RIGHT, only(dispatchClick(component, 440, 210, MouseEvent.BUTTON1)), "ambas: x = W/2");
    }

    private static void testClicNinguna() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardComponent component = new BoardComponent();
        component.setBoard(board);
        component.setSelectedTile(tile(904, 4, 4)); // ninguna

        eq(BoardSide.LEFT, only(dispatchClick(component, 200, 210, MouseEvent.BUTTON1)), "ninguna: clic en mitad izquierda emite LEFT");
        eq(BoardSide.RIGHT, only(dispatchClick(component, 700, 210, MouseEvent.BUTTON1)), "ninguna: clic en mitad derecha emite RIGHT");
        eq(BoardSide.RIGHT, only(dispatchClick(component, 440, 210, MouseEvent.BUTTON1)), "ninguna: x = W/2 emite RIGHT");
        eq(BoardSide.LEFT, only(dispatchClick(component, 439, 210, MouseEvent.BUTTON1)), "ninguna: x = W/2 - 1 emite LEFT");
    }

    private static void testClicInputDeshabilitado() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardComponent component = new BoardComponent();
        component.setBoard(board);
        component.setSelectedTile(tile(905, 2, 5)); // ambas

        component.setInputEnabled(false);
        eqInt(0, dispatchClick(component, 200, 210, MouseEvent.BUTTON1).size(), "inputEnabled=false: clic izquierdo no emite");
        eqInt(0, dispatchClick(component, 700, 210, MouseEvent.BUTTON1).size(), "inputEnabled=false: clic derecho no emite");

        // Tablero vacio + input deshabilitado tampoco emite
        board.clear();
        component.setSelectedTile(tile(906, 4, 4));
        eqInt(0, dispatchClick(component, 200, 210, MouseEvent.BUTTON1).size(), "inputEnabled=false con tablero vacio no emite");

        // Al rehabilitar vuelve a emitir
        buildBaseChain(board);
        component.setSelectedTile(tile(905, 2, 5));
        component.setInputEnabled(true);
        eq(BoardSide.LEFT, only(dispatchClick(component, 200, 210, MouseEvent.BUTTON1)), "inputEnabled=true vuelve a emitir");
    }

    private static void testClicIgnorado() throws Exception {
        Board board = Board.getInstance();
        buildBaseChain(board);
        BoardComponent component = new BoardComponent();
        component.setBoard(board);

        // Sin ficha seleccionada
        component.setSelectedTile(null);
        eqInt(0, dispatchClick(component, 200, 210, MouseEvent.BUTTON1).size(), "sin ficha seleccionada no emite");

        // Clic derecho
        component.setSelectedTile(tile(907, 2, 5));
        eqInt(0, dispatchClick(component, 200, 210, MouseEvent.BUTTON3).size(), "clic derecho no emite");
        eqInt(0, dispatchClick(component, 700, 210, MouseEvent.BUTTON2).size(), "clic con boton central no emite");

        // Sin listener: no debe lanzar excepciones
        component.setOnSideClickListener(null);
        dispatchRaw(component, 200, 210, MouseEvent.BUTTON1);

        // Sin tablero
        BoardComponent noBoard = new BoardComponent();
        noBoard.setSelectedTile(tile(908, 2, 5));
        eqInt(0, dispatchClick(noBoard, 200, 210, MouseEvent.BUTTON1).size(), "sin tablero (board null) no emite");
    }

    private static BoardSide only(List<BoardSide> received) {
        eqInt(1, received.size(), "se esperaba exactamente un evento de lado");
        return received.get(0);
    }
}
