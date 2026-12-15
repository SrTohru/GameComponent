package org.itson.mvc.Pool;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;

/**
 * Autoprueba headless del componente del pozo (MVC: PoolModel, PoolView,
 * PoolController y fachada PoolComponent). Sin JUnit.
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
        // ===== 1. PoolModel (sin Swing) =====
        PoolModel modelo = new PoolModel();
        check(modelo.getRemainingCount() == 0 && !modelo.isDrawEnabled(),
                "PoolModel inicia con 0 fichas y drawEnabled=false");
        modelo.setRemainingCount(0);
        check(modelo.getRemainingCount() == 0, "setRemainingCount(0) deja 0");
        modelo.setRemainingCount(14);
        check(modelo.getRemainingCount() == 14, "setRemainingCount(14) deja 14");
        modelo.setRemainingCount(-5);
        check(modelo.getRemainingCount() == 0, "valores negativos se normalizan a 0");
        modelo.setDrawEnabled(true);
        check(modelo.isDrawEnabled(), "setDrawEnabled(true) habilita el modelo");
        modelo.setDrawEnabled(false);
        check(!modelo.isDrawEnabled(), "setDrawEnabled(false) deshabilita el modelo");

        // ===== 2. PoolComponent: fachada y cableado MVC en el EDT =====
        AtomicReference<PoolComponent> ref = new AtomicReference<>();
        runOnEdt(() -> ref.set(new PoolComponent()));
        PoolComponent componente = ref.get();
        check(componente != null && componente.getPoolModel() != null
                && componente.getPoolView() != null && componente.getPoolController() != null,
                "PoolComponent construye modelo, vista y controlador");
        PoolModel poolModel = componente.getPoolModel();
        PoolView poolView = componente.getPoolView();
        PoolController poolController = componente.getPoolController();
        check(poolView.getModel() == poolModel, "la vista usa el modelo de la fachada");
        check(poolController.getModel() == poolModel && poolController.getView() == poolView,
                "el controlador usa el modelo y la vista de la fachada");
        MouseListener[] listeners = poolView.getMouseListeners();
        check(listeners.length == 1 && listeners[0] == poolController,
                "la vista solo tiene registrado el MouseListener del controlador");
        Dimension pref = poolView.getPreferredSize();
        check(pref.width >= 150 && pref.width <= 180 && pref.height >= 190 && pref.height <= 210,
                "tamano preferido cercano a 160x200, fue " + pref.width + "x" + pref.height);
        check(componente.getRemainingCount() == 0 && !componente.isDrawEnabled(),
                "la fachada inicia con 0 fichas y deshabilitada");

        // ===== 3. Contador desde la fachada =====
        runOnEdt(() -> componente.setRemainingCount(0));
        check(poolModel.getRemainingCount() == 0 && componente.getRemainingCount() == 0,
                "setRemainingCount(0) actualiza el modelo");
        runOnEdt(() -> componente.setRemainingCount(14));
        check(poolModel.getRemainingCount() == 14 && componente.getRemainingCount() == 14,
                "setRemainingCount(14) actualiza el modelo");
        runOnEdt(() -> componente.setRemainingCount(-3));
        check(poolModel.getRemainingCount() == 0, "la fachada normaliza negativos a 0");
        runOnEdt(() -> componente.setRemainingCount(14));

        // ===== 4. Habilitado/deshabilitado y cursor =====
        runOnEdt(() -> componente.setDrawEnabled(true));
        check(componente.isDrawEnabled() && poolModel.isDrawEnabled(),
                "setDrawEnabled(true) actualiza el modelo");
        check(poolView.getCursor().getType() == Cursor.HAND_CURSOR,
                "habilitado usa cursor mano");
        runOnEdt(() -> componente.setDrawEnabled(false));
        check(!componente.isDrawEnabled() && !poolModel.isDrawEnabled(),
                "setDrawEnabled(false) actualiza el modelo");
        check(poolView.getCursor().getType() == Cursor.DEFAULT_CURSOR,
                "deshabilitado usa cursor por defecto");
        runOnEdt(() -> componente.refresh());
        check(poolView.getCursor().getType() == Cursor.DEFAULT_CURSOR,
                "refresh sincroniza el cursor sin fallar");

        // ===== 5. Clic a traves del controlador (fachada) =====
        AtomicInteger clics = new AtomicInteger();
        runOnEdt(() -> componente.setOnDrawListener(clics::incrementAndGet));
        click(poolView, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 0, "clic izquierdo deshabilitado no llama al listener");
        runOnEdt(() -> componente.setDrawEnabled(true));
        click(poolView, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 1, "clic izquierdo habilitado llama al listener");
        click(poolView, MouseEvent.BUTTON3, InputEvent.BUTTON3_DOWN_MASK);
        check(clics.get() == 1, "clic derecho no llama al listener");
        click(poolView, MouseEvent.BUTTON2, InputEvent.BUTTON2_DOWN_MASK);
        check(clics.get() == 1, "clic central no llama al listener");
        runOnEdt(() -> componente.setDrawEnabled(false));
        click(poolView, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 1, "clic con drawEnabled=false no llama al listener");
        runOnEdt(() -> componente.setDrawEnabled(true));
        click(poolView, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 2, "varios clics habilitados llaman varias veces");
        runOnEdt(() -> componente.setOnDrawListener(null));
        click(poolView, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics.get() == 2, "sin listener el clic no falla ni llama");

        // ===== 6. Controlador directo con modelo/vista propios =====
        AtomicReference<PoolModel> m2Ref = new AtomicReference<>();
        AtomicReference<PoolView> v2Ref = new AtomicReference<>();
        AtomicReference<PoolController> c2Ref = new AtomicReference<>();
        runOnEdt(() -> {
            PoolModel m2 = new PoolModel();
            PoolView v2 = new PoolView(m2);
            PoolController c2 = new PoolController(m2, v2);
            m2Ref.set(m2);
            v2Ref.set(v2);
            c2Ref.set(c2);
        });
        PoolModel m2 = m2Ref.get();
        PoolView v2 = v2Ref.get();
        PoolController c2 = c2Ref.get();
        AtomicInteger clics2 = new AtomicInteger();
        runOnEdt(() -> c2.setOnDrawListener(clics2::incrementAndGet));
        click(v2, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics2.get() == 0, "controlador directo: deshabilitado no notifica");
        runOnEdt(() -> {
            m2.setDrawEnabled(true);
            c2.syncCursor();
            v2.refresh();
        });
        check(v2.getCursor().getType() == Cursor.HAND_CURSOR,
                "controlador directo: syncCursor aplica cursor mano");
        click(v2, MouseEvent.BUTTON1, InputEvent.BUTTON1_DOWN_MASK);
        check(clics2.get() == 1, "controlador directo: habilitado notifica el clic");

        // ===== 7. Renderizado de la vista (habilitado/deshabilitado y 0/14 fichas) =====
        runOnEdt(() -> {
            componente.setRemainingCount(14);
            componente.setDrawEnabled(true);
            componente.refresh();
        });
        BufferedImage enabled = render(poolView);
        check(paintedPixels(enabled) > 1000, "estado habilitado pinta pixeles");

        runOnEdt(() -> {
            componente.setDrawEnabled(false);
            componente.refresh();
        });
        BufferedImage disabled = render(poolView);
        check(paintedPixels(disabled) > 1000, "estado deshabilitado pinta pixeles");
        check(differingPixels(enabled, disabled) > 200,
                "habilitado y deshabilitado deben verse distintos");
        check(greenDominantPixels(enabled) > greenDominantPixels(disabled) + 100,
                "habilitado debe mostrar mas verde (resplandor/insignia) que deshabilitado");

        runOnEdt(() -> {
            componente.setRemainingCount(0);
            componente.refresh();
        });
        BufferedImage emptyDisabled = render(poolView);
        check(paintedPixels(emptyDisabled) > 1000, "pozo vacio deshabilitado pinta pixeles");
        check(differingPixels(emptyDisabled, disabled) > 50,
                "el contador vacio debe cambiar el dibujo respecto a 14 fichas");

        runOnEdt(() -> {
            componente.setDrawEnabled(true);
            componente.refresh();
        });
        BufferedImage emptyEnabled = render(poolView);
        check(paintedPixels(emptyEnabled) > 1000, "pozo vacio habilitado pinta pixeles");
        check(differingPixels(emptyEnabled, emptyDisabled) > 200,
                "pozo vacio habilitado y deshabilitado deben verse distintos");
    }
}
