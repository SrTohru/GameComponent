package org.itson.mvc.Pool;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;

/**
 * Autoprueba headless de PoolView (sin JUnit).
 */
public class PoolViewSelfTest {

    private static int pruebas = 0;

    private static void check(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new AssertionError(mensaje);
        }
        pruebas++;
    }

    private static void runOnEdt(Runnable r) throws Exception {
        if (SwingUtilities.isEventDispatchThread()) {
            r.run();
            return;
        }
        SwingUtilities.invokeAndWait(r);
    }

    private static void click(PoolView view, int button, int modifiers) throws Exception {
        runOnEdt(() -> {
            MouseEvent event = new MouseEvent(view, MouseEvent.MOUSE_CLICKED, System.currentTimeMillis(),
                    modifiers, 20, 20, 1, false, button);
            view.dispatchEvent(event);
        });
    }

    private static BufferedImage render(PoolView view) throws Exception {
        AtomicReference<BufferedImage> result = new AtomicReference<>();
        runOnEdt(() -> {
            Dimension size = view.getPreferredSize();
            view.setSize(size);
            view.doLayout();
            BufferedImage image = new BufferedImage(size.width, size.height, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            try {
                view.paint(g);
            } finally {
                g.dispose();
            }
            result.set(image);
        });
        return result.get();
    }

    private static int paintedPixels(BufferedImage image) {
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int differingPixels(BufferedImage a, BufferedImage b) {
        int count = 0;
        int w = Math.min(a.getWidth(), b.getWidth());
        int h = Math.min(a.getHeight(), b.getHeight());
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) {
                    count++;
                }
            }
        }
        return count;
    }

    private static int greenDominantPixels(BufferedImage image) {
        int count = 0;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int argb = image.getRGB(x, y);
                int alpha = (argb >>> 24) & 0xFF;
                int r = (argb >>> 16) & 0xFF;
                int g = (argb >>> 8) & 0xFF;
                int b = argb & 0xFF;
                if (alpha > 128 && g > r + 40 && g > b + 25) {
                    count++;
                }
            }
        }
        return count;
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        try {
            ejecutar();
            System.out.println("OK: " + pruebas + " pruebas");
        } catch (Throwable t) {
            System.err.println("FALLO: " + t.getMessage());
            t.printStackTrace(System.err);
            System.exit(1);
        }
    }

    private static void ejecutar() throws Exception {
        // 1. Creacion en el EDT.
        AtomicReference<PoolView> ref = new AtomicReference<>();
        runOnEdt(() -> ref.set(new PoolView()));
        PoolView view = ref.get();
        check(view != null, "PoolView debe instanciarse en el EDT");
        Dimension pref = view.getPreferredSize();
        check(pref.width >= 150 && pref.width <= 180 && pref.height >= 190 && pref.height <= 210,
                "tamano preferido cercano a 160x200, fue " + pref.width + "x" + pref.height);
        check(!view.isDrawEnabled(), "drawEnabled inicia en false");
        check(view.getRemainingCount() == 0, "remainingCount inicia en 0");

        // 2. Contador de fichas: 0 y 14.
        runOnEdt(() -> view.setRemainingCount(0));
        check(view.getRemainingCount() == 0, "setRemainingCount(0) debe dejar 0");
        runOnEdt(() -> view.setRemainingCount(14));
        check(view.getRemainingCount() == 14, "setRemainingCount(14) debe dejar 14");
        runOnEdt(() -> view.setRemainingCount(-5));
        check(view.getRemainingCount() == 0, "valores negativos se normalizan a 0");
        runOnEdt(() -> view.setRemainingCount(14));

        // 3. Habilitado/deshabilitado y cursor.
        runOnEdt(() -> view.setDrawEnabled(true));
        check(view.isDrawEnabled(), "setDrawEnabled(true) debe habilitar");
        check(view.getCursor().getType() == Cursor.HAND_CURSOR, "habilitado usa cursor mano");
        runOnEdt(() -> view.setDrawEnabled(false));
        check(!view.isDrawEnabled(), "setDrawEnabled(false) debe deshabilitar");
        check(view.getCursor().getType() == Cursor.DEFAULT_CURSOR, "deshabilitado usa cursor por defecto");
        runOnEdt(() -> view.refresh());

        // 4. Clic izquierdo: solo dispara cuando esta habilitado y hay listener.
        AtomicInteger clics = new AtomicInteger();
        runOnEdt(() -> view.setOnDrawListener(clics::incrementAndGet));
        click(view, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 0, "clic izquierdo deshabilitado no llama al listener");
        runOnEdt(() -> view.setDrawEnabled(true));
        click(view, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 1, "clic izquierdo habilitado llama al listener");
        click(view, MouseEvent.BUTTON3, InputEvent.BUTTON3_DOWN_MASK);
        check(clics.get() == 1, "clic derecho no llama al listener");
        click(view, MouseEvent.BUTTON2, InputEvent.BUTTON2_DOWN_MASK);
        check(clics.get() == 1, "clic central no llama al listener");
        runOnEdt(() -> view.setDrawEnabled(false));
        click(view, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 1, "clic con drawEnabled=false no llama al listener");
        runOnEdt(() -> view.setDrawEnabled(true));
        click(view, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 2, "varios clics habilitados llaman varias veces");
        runOnEdt(() -> view.setOnDrawListener(null));
        click(view, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 2, "sin listener el clic no falla ni llama");

        // 5. Renderizado offscreen en ambos estados.
        runOnEdt(() -> {
            view.setRemainingCount(14);
            view.setDrawEnabled(true);
            view.refresh();
        });
        BufferedImage enabled = render(view);
        check(paintedPixels(enabled) > 1000, "estado habilitado pinta pixeles");

        runOnEdt(() -> view.setDrawEnabled(false));
        BufferedImage disabled = render(view);
        check(paintedPixels(disabled) > 1000, "estado deshabilitado pinta pixeles");
        check(differingPixels(enabled, disabled) > 200,
                "habilitado y deshabilitado deben verse distintos");
        check(greenDominantPixels(enabled) > greenDominantPixels(disabled) + 100,
                "habilitado debe mostrar mas verde (resplandor/insignia) que deshabilitado");

        // 6. Renderizado con pozo vacio (0 fichas) en ambos estados.
        runOnEdt(() -> {
            view.setRemainingCount(0);
            view.setDrawEnabled(false);
        });
        BufferedImage emptyDisabled = render(view);
        check(paintedPixels(emptyDisabled) > 1000, "pozo vacio deshabilitado pinta pixeles");
        check(differingPixels(emptyDisabled, disabled) > 50,
                "el contador vacio debe cambiar el dibujo respecto a 14 fichas");

        runOnEdt(() -> view.setDrawEnabled(true));
        BufferedImage emptyEnabled = render(view);
        check(paintedPixels(emptyEnabled) > 1000, "pozo vacio habilitado pinta pixeles");
        check(differingPixels(emptyEnabled, emptyDisabled) > 200,
                "pozo vacio habilitado y deshabilitado deben verse distintos");
    }
}
