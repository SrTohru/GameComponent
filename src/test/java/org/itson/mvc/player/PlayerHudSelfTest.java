package org.itson.mvc.player;

import java.awt.Component;
import java.awt.Container;
import java.awt.Graphics2D;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.Side;
import org.itson.game.PlayerProfile;
import org.itson.mvc.tile.TileView;

/**
 * Pruebas headless (sin JUnit) de HandView y PlayerInfoPanel.
 */
public class PlayerHudSelfTest {

    private static int passed = 0;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        try {
            SwingUtilities.invokeAndWait(PlayerHudSelfTest::runAll);
        } catch (Throwable t) {
            Throwable cause = (t instanceof InvocationTargetException && t.getCause() != null) ? t.getCause() : t;
            cause.printStackTrace();
            System.out.println("FALLO: excepcion no controlada: " + cause);
            System.exit(1);
        }
        if (!failures.isEmpty()) {
            for (String failure : failures) {
                System.out.println("FALLO: " + failure);
            }
            System.out.println("FALLIDAS: " + failures.size() + " de " + (passed + failures.size()));
            System.exit(1);
        }
        System.out.println("OK: " + passed + " pruebas");
    }

    private static void check(boolean condition, String description) {
        if (condition) {
            passed++;
        } else {
            failures.add(description);
        }
    }

    private static Tile tile(int id, int a, int b) {
        return new Tile(id, new FaceTile(Side.LEFT, a), new FaceTile(Side.RIGHT, b), false);
    }

    private static void runAll() {
        testHandView();
        testHandViewManyTiles();
        testPlayerInfoPanel();
    }

    private static void testHandView() {
        Tile t1 = tile(1, 3, 5);
        Tile t2 = tile(2, 6, 6);
        Tile t3 = tile(3, 0, 4);
        List<Tile> hand = Arrays.asList(t1, t2, t3);

        HandView handView = new HandView();
        boolean prefOk = handView.getPreferredSize().width == 1000
                && handView.getPreferredSize().height >= 140
                && handView.getPreferredSize().height <= 190;
        check(prefOk, "HandView tamano preferido ~1000x150 (fue "
                + handView.getPreferredSize().width + "x" + handView.getPreferredSize().height + ")");
        check(!handView.isOpaque(), "HandView debe ser no opaco para pintar fondo redondeado");

        // Cabecera: no deben lanzar excepciones.
        boolean headerOk = true;
        try {
            handView.setPlayerName("El_Gallo");
            handView.setAvatarPath("/avatars/El_Gallo.jpg");
            handView.setTurnIndicator(true);
            handView.setTurnIndicator(false);
            handView.setAvatarPath(null);
            handView.setAvatarPath("/avatars/no_existe.jpg");
            handView.setAvatarPath("/avatars/El_Gallo.jpg");
            handView.setPlayerName("");
            handView.setPlayerName("El_Gallo");
        } catch (RuntimeException ex) {
            headerOk = false;
        }
        check(headerOk, "setPlayerName/setAvatarPath/setTurnIndicator no lanzan");

        handView.setTiles(hand);
        List<TileView> views = findComponents(handView, TileView.class);
        check(views.size() == 3, "setTiles con 3 fichas crea 3 TileView hijas (creo " + views.size() + ")");
        boolean idsOk = views.size() == 3
                && views.get(0).getTile().getId() == 1
                && views.get(1).getTile().getId() == 2
                && views.get(2).getTile().getId() == 3;
        check(idsOk, "Las TileView corresponden a las fichas recibidas en orden");
        check(handView.getTiles().size() == 3, "getTiles devuelve las 3 fichas actuales");

        // Clic en la segunda ficha -> listener recibe la ficha y se marca seleccion.
        AtomicReference<Tile> received = new AtomicReference<>();
        AtomicInteger calls = new AtomicInteger();
        handView.setOnTileSelectedListener(tile -> {
            received.set(tile);
            calls.incrementAndGet();
        });
        click(views.get(1));
        check(received.get() == t2 && calls.get() == 1, "Clic en TileView notifica al listener con la ficha");
        check(views.get(1).isSelected() && !views.get(0).isSelected() && !views.get(2).isSelected(),
                "Clic en TileView marca solo esa TileView como seleccionada");

        // setSelectedTile marca la TileView con el id correcto.
        handView.setSelectedTile(t3);
        check(!views.get(0).isSelected() && !views.get(1).isSelected() && views.get(2).isSelected(),
                "setSelectedTile(t3) marca isSelected() en la TileView con id 3");
        Tile sameIdOtherInstance = tile(1, 3, 5);
        handView.setSelectedTile(sameIdOtherInstance);
        check(views.get(0).isSelected() && !views.get(1).isSelected() && !views.get(2).isSelected(),
                "setSelectedTile compara por getId()");
        handView.setSelectedTile(null);
        check(!views.get(0).isSelected() && !views.get(1).isSelected() && !views.get(2).isSelected(),
                "setSelectedTile(null) limpia la seleccion");

        // setInputEnabled(false): ignora clics.
        handView.setInputEnabled(false);
        int callsBefore = calls.get();
        click(views.get(0));
        check(calls.get() == callsBefore, "Con setInputEnabled(false) el clic no notifica al listener");
        check(!views.get(0).isSelected(), "Con setInputEnabled(false) el clic no altera la seleccion");
        handView.setInputEnabled(true);
        click(views.get(0));
        check(calls.get() == callsBefore + 1 && received.get() == t1,
                "Al reactivar setInputEnabled(true) el clic vuelve a notificar");

        // setTiles limpia la seleccion y reconstruye.
        handView.setSelectedTile(t2);
        handView.setTiles(Arrays.asList(t1, t3));
        List<TileView> rebuilt = findComponents(handView, TileView.class);
        check(rebuilt.size() == 2, "setTiles reconstruye las TileView (2 fichas)");
        boolean anySelected = false;
        for (TileView view : rebuilt) {
            anySelected |= view.isSelected();
        }
        check(!anySelected, "setTiles limpia la seleccion previa");

        // Sin fichas: etiqueta "Sin fichas" y ninguna TileView.
        handView.setTiles(Collections.emptyList());
        check(findComponents(handView, TileView.class).isEmpty(), "setTiles vacio elimina todas las TileView");
        check(hasLabelWithText(handView, "Sin fichas"), "Sin fichas muestra la etiqueta 'Sin fichas'");
        handView.setTiles(null);
        check(hasLabelWithText(handView, "Sin fichas"), "setTiles(null) se trata como mano vacia sin lanzar");

        // Render: con turno activo/desactivado, input activo/desactivado, con y sin fichas.
        boolean renderOk = true;
        try {
            handView.setTiles(hand);
            handView.setTurnIndicator(true);
            handView.setInputEnabled(true);
            BufferedImage img1 = render(handView, 1000, 160);
            check(hasVisiblePixels(img1), "Render de HandView (turno activo, input activo) pinta pixeles");

            handView.setTurnIndicator(false);
            handView.setInputEnabled(false);
            BufferedImage img2 = render(handView, 1000, 160);
            check(hasVisiblePixels(img2), "Render de HandView (sin turno, input desactivado) pinta pixeles");

            handView.setTiles(Collections.emptyList());
            BufferedImage img3 = render(handView, 1000, 160);
            check(hasVisiblePixels(img3), "Render de HandView vacio pinta pixeles");
        } catch (RuntimeException ex) {
            renderOk = false;
            ex.printStackTrace();
        }
        check(renderOk, "Renderizar HandView a BufferedImage no lanza excepciones");
    }

    private static void testHandViewManyTiles() {
        HandView handView = new HandView();
        handView.setPlayerName("La_dama");
        handView.setAvatarPath("/avatars/La_dama.jpg");
        List<Tile> all = new ArrayList<>();
        for (int i = 1; i <= 28; i++) {
            all.add(tile(i, i % 7, (i * 3) % 7));
        }
        boolean ok = true;
        try {
            handView.setTiles(all);
            List<TileView> views = findComponents(handView, TileView.class);
            check(views.size() == 28, "HandView soporta 28 fichas (creo " + views.size() + " TileView)");
            BufferedImage img = render(handView, 1000, 160);
            check(hasVisiblePixels(img), "Render de HandView con 28 fichas pinta pixeles");
            handView.setSelectedTile(all.get(27));
            check(views.get(27).isSelected(), "La ficha 28 puede seleccionarse");
        } catch (RuntimeException ex) {
            ok = false;
            ex.printStackTrace();
        }
        check(ok, "HandView con 28 fichas no lanza excepciones");
    }

    private static void testPlayerInfoPanel() {
        PlayerProfile profile = new PlayerProfile("El_Gallo");
        PlayerInfoPanel panel = new PlayerInfoPanel(profile);
        check(panel.getProfile() == profile, "PlayerInfoPanel.getProfile devuelve el perfil recibido");
        boolean prefOk = panel.getPreferredSize().width == 204
                && panel.getPreferredSize().height >= 90
                && panel.getPreferredSize().height <= 110;
        check(prefOk, "PlayerInfoPanel tamano preferido ~204x96 (fue "
                + panel.getPreferredSize().width + "x" + panel.getPreferredSize().height + ")");
        check(!panel.isOpaque(), "PlayerInfoPanel debe ser no opaco para pintar tarjeta redondeada");
        check(hasLabelWithText(panel, "El_Gallo"), "PlayerInfoPanel muestra el nombre del perfil");
        check(hasLabelWithText(panel, "Fichas: 0"), "PlayerInfoPanel inicia con Fichas: 0");

        boolean apiOk = true;
        try {
            panel.setTileCount(7);
            check(hasLabelWithText(panel, "Fichas: 7"), "setTileCount(7) muestra 'Fichas: 7'");

            panel.setActiveTurn(true);
            check(hasLabelWithText(panel, "TURNO"), "setActiveTurn(true) muestra insignia TURNO");
            panel.setActiveTurn(false);
            check(!hasLabelWithText(panel, "TURNO"), "setActiveTurn(false) oculta insignia TURNO");

            panel.setPoints(12);
            check(hasLabelWithText(panel, "Puntos: 12"), "setPoints(12) muestra 'Puntos: 12'");
            panel.setTileCount(5);
            check(hasLabelWithText(panel, "Puntos: 12"),
                    "setTileCount mientras hay puntos mantiene 'Puntos: 12'");
            panel.setPoints(null);
            check(hasLabelWithText(panel, "Fichas: 5"),
                    "setPoints(null) vuelve a 'Fichas: N' con el ultimo conteo guardado (5)");
            panel.setTileCount(7);
            panel.setPoints(3);
            panel.setPoints(null);
            check(hasLabelWithText(panel, "Fichas: 7"),
                    "setTileCount(7) se conserva tras setPoints(3) y setPoints(null)");

            panel.setWinner(true);
            check(hasLabelWithText(panel, "GANADOR"), "setWinner(true) muestra insignia GANADOR");
            panel.setActiveTurn(true);
            check(hasLabelWithText(panel, "GANADOR"), "Con ganador activo la insignia GANADOR prevalece");
            panel.setActiveTurn(false);
            panel.setWinner(false);
            check(!hasLabelWithText(panel, "GANADOR"), "setWinner(false) oculta insignia GANADOR");
        } catch (RuntimeException ex) {
            apiOk = false;
            ex.printStackTrace();
        }
        check(apiOk, "API de PlayerInfoPanel no lanza excepciones");

        boolean renderOk = true;
        try {
            BufferedImage img1 = render(panel, 204, 96);
            check(hasVisiblePixels(img1), "Render de PlayerInfoPanel idle pinta pixeles");
            panel.setActiveTurn(true);
            BufferedImage img2 = render(panel, 204, 96);
            check(hasVisiblePixels(img2), "Render de PlayerInfoPanel en turno pinta pixeles");
            panel.setActiveTurn(false);
            panel.setPoints(42);
            panel.setWinner(true);
            BufferedImage img3 = render(panel, 204, 96);
            check(hasVisiblePixels(img3), "Render de PlayerInfoPanel ganador con puntos pinta pixeles");
        } catch (RuntimeException ex) {
            renderOk = false;
            ex.printStackTrace();
        }
        check(renderOk, "Renderizar PlayerInfoPanel a BufferedImage no lanza excepciones");

        boolean minimalOk = true;
        try {
            PlayerProfile minimal = new PlayerProfile("La_dama");
            PlayerInfoPanel other = new PlayerInfoPanel(minimal);
            other.setTileCount(7);
            other.setPoints(null);
            other.setActiveTurn(true);
            other.setWinner(true);
            render(other, 204, 96);
            check(hasLabelWithText(other, "Fichas: 7"), "Otro perfil conserva su contador Fichas: 7");
        } catch (RuntimeException ex) {
            minimalOk = false;
            ex.printStackTrace();
        }
        check(minimalOk, "Segundo PlayerInfoPanel funciona sin excepciones");
    }

    private static void click(Component component) {
        long now = System.currentTimeMillis();
        MouseEvent event = new MouseEvent(component, MouseEvent.MOUSE_CLICKED, now,
                InputEvent.BUTTON1_DOWN_MASK, 10, 10, 1, false, MouseEvent.BUTTON1);
        component.dispatchEvent(event);
    }

    private static <T extends Component> List<T> findComponents(Component root, Class<T> type) {
        List<T> result = new ArrayList<>();
        collectComponents(root, type, result);
        return result;
    }

    private static <T extends Component> void collectComponents(Component component, Class<T> type,
            List<T> result) {
        if (type.isInstance(component)) {
            result.add(type.cast(component));
        }
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                collectComponents(child, type, result);
            }
        }
    }

    private static boolean hasLabelWithText(Component root, String expected) {
        List<JLabel> labels = findComponents(root, JLabel.class);
        for (JLabel label : labels) {
            String text = label.getText();
            if (text != null && text.contains(expected)) {
                return true;
            }
        }
        return false;
    }

    private static BufferedImage render(JPanel panel, int width, int height) {
        panel.setSize(width, height);
        layoutRecursively(panel);
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        try {
            panel.paint(g2);
        } finally {
            g2.dispose();
        }
        return image;
    }

    private static void layoutRecursively(Component component) {
        component.doLayout();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) {
                layoutRecursively(child);
            }
        }
    }

    private static boolean hasVisiblePixels(BufferedImage image) {
        int step = 4;
        for (int y = 0; y < image.getHeight(); y += step) {
            for (int x = 0; x < image.getWidth(); x += step) {
                if ((image.getRGB(x, y) >>> 24) > 0) {
                    return true;
                }
            }
        }
        return false;
    }
}
