package org.itson.mvc.tile;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.Side;

/**
 * Prueba automatica sin JUnit del render de fichas y de TileView.
 * Ejecutar con: java -Djava.awt.headless=true -cp ... org.itson.mvc.tile.TileRenderingSelfTest
 */
public class TileRenderingSelfTest {

    private static int passed = 0;

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passed++;
    }

    private static Tile makeTile(int id, int a, int b) {
        return new Tile(id, new FaceTile(Side.LEFT, a), new FaceTile(Side.RIGHT, b), false);
    }

    private static BufferedImage render(int a, int b, int w, int h, boolean vertical,
            boolean faceDown, boolean selected, boolean playable) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        try {
            TileRenderer.paintTile(g2, new Rectangle(0, 0, w, h), a, b, vertical, faceDown,
                    selected, playable);
        } finally {
            g2.dispose();
        }
        return img;
    }

    private static int nonTransparentPixels(BufferedImage img) {
        int count = 0;
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                if ((img.getRGB(x, y) >>> 24) != 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int distinctColors(BufferedImage img) {
        Set<Integer> colors = new HashSet<>();
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                colors.add(img.getRGB(x, y));
            }
        }
        return colors.size();
    }

    private static boolean samePixels(BufferedImage a, BufferedImage b) {
        if (a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight()) {
            return false;
        }
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void assertValidTileImage(BufferedImage img, String label) {
        int total = img.getWidth() * img.getHeight();
        int opaque = nonTransparentPixels(img);
        int colors = distinctColors(img);
        check(opaque > total * 0.45, label + ": muy pocos pixeles no transparentes (" + opaque + "/" + total + ")");
        check(colors >= 12, label + ": imagen poco variada (" + colors + " colores)");
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        try {
            testRenderFaceUp();
            testRenderFaceDownAndStates();
            testRendererRobustness();
            testGraphicsStatePreserved();
            testTileView();
        } catch (Throwable t) {
            System.err.println("FALLO: " + t.getMessage());
            t.printStackTrace(System.err);
            System.exit(1);
        }
        System.out.println("OK: " + passed + " pruebas");
    }

    private static void testRenderFaceUp() {
        int[][] sizes = {{56, 92}, {92, 56}, {44, 78}, {70, 36}};
        for (int a = 0; a <= 6; a++) {
            for (int b = 0; b <= 6; b++) {
                BufferedImage v = render(a, b, 56, 92, true, false, false, false);
                assertValidTileImage(v, "vertical " + a + "|" + b);
                BufferedImage h = render(a, b, 92, 56, false, false, false, false);
                assertValidTileImage(h, "horizontal " + a + "|" + b);
                Tile tile = makeTile(a * 7 + b + 1, a, b);
                BufferedImage fromTile = new BufferedImage(56, 92, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g2 = fromTile.createGraphics();
                try {
                    TileRenderer.paintTile(g2, new Rectangle(0, 0, 56, 92), tile, true, false, false, false);
                } finally {
                    g2.dispose();
                }
                check(samePixels(v, fromTile), "paintTile(Tile) debe coincidir con paintTile(valores) para " + a + "|" + b);
            }
        }
        // Tamano minimo y grande
        for (int[] s : sizes) {
            BufferedImage img = render(5, 2, s[0], s[1], s[1] > s[0], false, false, false);
            assertValidTileImage(img, "tamano " + s[0] + "x" + s[1]);
        }
        BufferedImage big = render(4, 3, 180, 300, true, false, false, false);
        assertValidTileImage(big, "grande 180x300");

        // Los pips deben diferenciar valores y la orientacion debe importar.
        BufferedImage blank = render(0, 0, 92, 92, true, false, false, false);
        BufferedImage six = render(6, 6, 92, 92, true, false, false, false);
        check(!samePixels(blank, six), "0|0 y 6|6 deben verse distintos");
        BufferedImage oneSix = render(1, 6, 92, 92, true, false, false, false);
        BufferedImage sixOne = render(6, 1, 92, 92, true, false, false, false);
        check(!samePixels(oneSix, sixOne), "1|6 y 6|1 deben verse distintos");
        BufferedImage vert = render(1, 6, 92, 92, true, false, false, false);
        BufferedImage horiz = render(1, 6, 92, 92, false, false, false, false);
        check(!samePixels(vert, horiz), "vertical y horizontal deben verse distintos");
        for (int v = 1; v <= 6; v++) {
            BufferedImage img = render(v, 0, 92, 92, true, false, false, false);
            assertValidTileImage(img, "valor " + v);
        }
    }

    private static void testRenderFaceDownAndStates() {
        BufferedImage backV = render(3, 5, 56, 92, true, true, false, false);
        BufferedImage backH = render(3, 5, 92, 56, false, true, false, false);
        assertValidTileImage(backV, "dorso vertical");
        assertValidTileImage(backH, "dorso horizontal");
        BufferedImage face = render(3, 5, 56, 92, true, false, false, false);
        check(!samePixels(backV, face), "el dorso debe ser distinto a la cara");

        BufferedImage[] states = {
            render(6, 6, 56, 92, true, false, true, false),
            render(2, 4, 92, 56, false, false, true, false),
            render(2, 4, 56, 92, true, false, false, true),
            render(2, 4, 92, 56, false, false, false, true),
            render(2, 4, 56, 92, true, false, true, true),
            render(2, 4, 56, 92, true, true, true, false),
            render(2, 4, 56, 92, true, true, false, true)
        };
        String[] labels = {"selected vertical", "selected horizontal", "playable vertical",
            "playable horizontal", "selected+playable", "dorso selected", "dorso playable"};
        for (int i = 0; i < states.length; i++) {
            assertValidTileImage(states[i], labels[i]);
        }
        BufferedImage normal = render(6, 6, 56, 92, true, false, false, false);
        check(!samePixels(normal, states[0]), "selected debe cambiar el dibujo");
        check(!samePixels(normal, states[2]), "playable debe cambiar el dibujo");
        check(!samePixels(backV, states[5]), "selected debe cambiar el dorso");
        check(!samePixels(backV, states[6]), "playable debe cambiar el dorso");
    }

    private static void testRendererRobustness() {
        BufferedImage img = new BufferedImage(40, 40, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        try {
            TileRenderer.paintTile(g2, new Rectangle(0, 0, 30, 30), (Tile) null, true, false, false, false);
            TileRenderer.paintTile(null, new Rectangle(0, 0, 30, 30), 1, 2, true, false, false, false);
            TileRenderer.paintTile(g2, null, 1, 2, true, false, false, false);
            TileRenderer.paintTile(g2, null, makeTile(1, 1, 2), true, false, false, false);
            TileRenderer.paintTile(g2, new Rectangle(0, 0, 0, 0), 1, 2, true, false, false, false);
            TileRenderer.paintTile(g2, new Rectangle(0, 0, 1, 1), 1, 2, true, false, false, false);
            TileRenderer.paintTile(g2, new Rectangle(0, 0, 2, 2), 1, 2, true, false, false, false);
            TileRenderer.paintTile(g2, new Rectangle(0, 0, -10, 10), 1, 2, true, false, false, false);
            TileRenderer.paintTile(g2, new Rectangle(0, 0, 4, 4), 6, 6, true, false, true, true);
            TileRenderer.paintTile(g2, new Rectangle(0, 0, 4, 4), 6, 6, false, true, true, true);
            Tile emptyTile = new Tile();
            TileRenderer.paintTile(g2, new Rectangle(0, 0, 30, 30), emptyTile, true, false, false, false);
            TileRenderer.paintTile(g2, new Rectangle(0, 0, 30, 30), -3, 99, true, false, false, false);
        } catch (RuntimeException e) {
            check(false, "TileRenderer lanzo excepcion con entradas invalidas: " + e);
        } finally {
            g2.dispose();
        }
        check(true, "TileRenderer tolera entradas nulas o diminutas");
    }

    private static void testGraphicsStatePreserved() {
        BufferedImage img = new BufferedImage(80, 120, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        try {
            Color originalColor = new Color(12, 34, 56);
            g2.setColor(originalColor);
            g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                    java.awt.RenderingHints.VALUE_ANTIALIAS_OFF);
            TileRenderer.paintTile(g2, new Rectangle(0, 0, 80, 120), 5, 3, true, false, true, true);
            check(g2.getColor().equals(originalColor), "paintTile no debe alterar el color del Graphics2D original");
            check(g2.getRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING)
                    == java.awt.RenderingHints.VALUE_ANTIALIAS_OFF,
                    "paintTile no debe alterar el antialiasing del Graphics2D original");
        } finally {
            g2.dispose();
        }
        check(true, "Graphics2D original intacto tras paintTile");
    }

    private static void testTileView() throws Exception {
        AtomicReference<Throwable> error = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            try {
                Tile tile = makeTile(7, 2, 5);
                TileView view = new TileView(tile);
                check(view.getTile() == tile, "getTile debe devolver la ficha");
                check(!view.isFaceDown(), "por defecto boca arriba");
                check(!view.isSelected(), "por defecto no seleccionada");
                check(!view.isPlayable(), "por defecto no jugable");
                check(view.isVertical(), "por defecto vertical");
                check(!view.isOpaque(), "TileView debe ser no opaca");
                Dimension prefV = view.getPreferredSize();
                check(prefV.width == 56 && prefV.height == 92,
                        "preferido vertical debe ser 56x92, fue " + prefV.width + "x" + prefV.height);

                view.setVertical(false);
                Dimension prefH = view.getPreferredSize();
                check(!view.isVertical(), "setVertical(false)");
                check(prefH.width == 92 && prefH.height == 56,
                        "preferido horizontal debe ser 92x56, fue " + prefH.width + "x" + prefH.height);
                view.setVertical(true);
                check(view.isVertical(), "setVertical(true)");
                check(view.getPreferredSize().width == 56 && view.getPreferredSize().height == 92,
                        "preferido vuelve a 56x92");

                view.setSelected(true);
                check(view.isSelected(), "setSelected(true)");
                view.setSelected(false);
                check(!view.isSelected(), "setSelected(false)");
                view.setPlayable(true);
                check(view.isPlayable(), "setPlayable(true)");
                view.setPlayable(false);
                check(!view.isPlayable(), "setPlayable(false)");

                // Pintado real del JPanel en un BufferedImage.
                view.setSelected(true);
                view.setPlayable(true);
                view.setSize(view.getPreferredSize());
                BufferedImage painted = new BufferedImage(56, 92, BufferedImage.TYPE_INT_ARGB);
                Graphics2D pg = painted.createGraphics();
                try {
                    view.paint(pg);
                } finally {
                    pg.dispose();
                }
                assertValidTileImage(painted, "TileView pintada");
                check(samePixels(painted, render(2, 5, 56, 92, true, false, true, true)),
                        "TileView debe pintar con TileRenderer usando su estado");
                check(!samePixels(painted, render(2, 5, 56, 92, true, false, false, false)),
                        "TileView selected/playable debe diferir de la ficha normal");

                // Cursor y clic con listener.
                TileView clickable = new TileView(tile);
                check(clickable.getCursor().getType() == Cursor.DEFAULT_CURSOR,
                        "sin listener el cursor es por defecto");
                AtomicInteger clicks = new AtomicInteger();
                AtomicReference<Tile> received = new AtomicReference<>();
                clickable.setOnClickListener(t -> {
                    clicks.incrementAndGet();
                    received.set(t);
                });
                check(clickable.getCursor().getType() == Cursor.HAND_CURSOR,
                        "con listener el cursor es mano");
                dispatchClick(clickable, MouseEvent.BUTTON1);
                check(clicks.get() == 1 && received.get() == tile,
                        "clic izquierdo debe disparar listener con la ficha");
                dispatchClick(clickable, MouseEvent.BUTTON3);
                check(clicks.get() == 1, "clic derecho no debe disparar listener");

                clickable.setFaceDown(true);
                check(clickable.isFaceDown(), "setFaceDown(true)");
                check(clickable.getCursor().getType() == Cursor.DEFAULT_CURSOR,
                        "boca abajo el cursor es por defecto");
                dispatchClick(clickable, MouseEvent.BUTTON1);
                check(clicks.get() == 1, "boca abajo no debe disparar listener");
                clickable.setFaceDown(false);
                check(!clickable.isFaceDown(), "setFaceDown(false)");
                check(clickable.getCursor().getType() == Cursor.HAND_CURSOR,
                        "al volver boca arriba el cursor es mano");
                dispatchClick(clickable, MouseEvent.BUTTON1);
                check(clicks.get() == 2, "boca arriba vuelve a disparar listener");

                clickable.setOnClickListener(null);
                check(clickable.getCursor().getType() == Cursor.DEFAULT_CURSOR,
                        "sin listener vuelve el cursor por defecto");
                dispatchClick(clickable, MouseEvent.BUTTON1);
                check(clicks.get() == 2, "sin listener no debe disparar nada");

                TileView faceDownView = new TileView(tile, true);
                check(faceDownView.isFaceDown(), "constructor TileView(tile, true)");
                AtomicInteger hiddenClicks = new AtomicInteger();
                faceDownView.setOnClickListener(t -> hiddenClicks.incrementAndGet());
                check(faceDownView.getCursor().getType() == Cursor.DEFAULT_CURSOR,
                        "TileView(tile, true) con listener mantiene cursor por defecto");
                dispatchClick(faceDownView, MouseEvent.BUTTON1);
                check(hiddenClicks.get() == 0, "TileView boca abajo no dispara listener");

                faceDownView.refresh();
                faceDownView.setSize(56, 92);
                BufferedImage backImg = new BufferedImage(56, 92, BufferedImage.TYPE_INT_ARGB);
                Graphics2D bg = backImg.createGraphics();
                try {
                    faceDownView.paint(bg);
                } finally {
                    bg.dispose();
                }
                assertValidTileImage(backImg, "TileView boca abajo");

                // TileView con tile null no debe romper al pintar.
                TileView nullView = new TileView(null);
                nullView.setSize(56, 92);
                BufferedImage nullImg = new BufferedImage(56, 92, BufferedImage.TYPE_INT_ARGB);
                Graphics2D ng = nullImg.createGraphics();
                try {
                    nullView.paint(ng);
                } finally {
                    ng.dispose();
                }
                check(nullView.getTile() == null, "TileView admite ficha null");
            } catch (Throwable t) {
                error.set(t);
            }
        });
        if (error.get() != null) {
            throw new AssertionError("Fallo en pruebas de TileView: " + error.get().getMessage(), error.get());
        }
    }

    private static void dispatchClick(TileView view, int button) {
        MouseEvent event = new MouseEvent(view, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(), 0,
                10, 10, 1, false, button);
        view.dispatchEvent(event);
    }
}
