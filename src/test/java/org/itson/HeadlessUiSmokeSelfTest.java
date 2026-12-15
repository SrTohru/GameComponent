package org.itson;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.SwingUtilities;
import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.Orientation;
import org.itson.domaincomponent.enums.Side;
import org.itson.enums.ImagesSourcers;
import org.itson.game.GameSession;
import org.itson.game.PlayerProfile;
import org.itson.mvc.tile.TileRenderer;

/**
 * Smoke test headless minimo usando SOLO las APIs estables (GameSession,
 * PlayerProfile, ImagesSourcers, TileRenderer). Los smoke tests de los
 * componentes MVC (TileComponent, BoardComponent, HandComponent,
 * PlayerInfoComponent, PoolComponent, MatchModel) quedan pendientes para una
 * segunda pasada cuando se integre el refactor MVC.
 */
public class HeadlessUiSmokeSelfTest {

    private static int passed = 0;
    private static int failed = 0;

    private interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        run("preparacion de sesion + renderizado headless de recursos estables", HeadlessUiSmokeSelfTest::testSmoke);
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

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void eqInt(int expected, int actual, String message) {
        if (expected != actual) {
            throw new AssertionError(message + " (esperado: " + expected + ", actual: " + actual + ")");
        }
    }

    private static void testSmoke() throws Exception {
        check(java.awt.GraphicsEnvironment.isHeadless(), "El smoke test debe correr en modo headless");

        // Preparar sesion como lo haria el lobby (4 perfiles, 7 fichas)
        GameSession session = GameSession.getInstance();
        session.reset();
        List<PlayerProfile> profiles = new ArrayList<>();
        for (String key : session.getAllAvatarKeys().subList(0, 4)) {
            profiles.add(new PlayerProfile(key));
        }
        session.setProfiles(profiles);
        session.setTilesPerPlayer(7);
        eqInt(4, session.getPlayerCount(), "4 perfiles configurados");
        eqInt(7, session.getTilesPerPlayer(), "7 fichas por jugador");

        // Cargar imagenes e iconos en EDT (como lo harian las vistas)
        final Throwable[] error = new Throwable[1];
        final int[] rendered = new int[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                for (PlayerProfile profile : profiles) {
                    ImageIcon icon = ImagesSourcers.loadIcon(profile.getAvatarResourcePath());
                    check(icon != null && icon.getIconWidth() > 0 && icon.getIconHeight() > 0,
                            "icono de avatar cargado para " + profile.getName());
                }
                BufferedImage fondo = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_FONDO_MATCH());
                BufferedImage tablero = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_BOARD());
                BufferedImage pozo = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_POOL());
                BufferedImage pausa = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_PAUSA());
                BufferedImage dorso = ImagesSourcers.loadImage(ImagesSourcers.getSOURCE_IMAGE_TILE_BACK());
                check(fondo != null && tablero != null && pozo != null && pausa != null && dorso != null,
                        "recursos principales cargados en headless");

                // Render sintetico de una mano de 7 fichas y el tablero con TileRenderer
                BufferedImage canvas = new BufferedImage(800, 300, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = canvas.createGraphics();
                try {
                    g.setColor(new Color(20, 60, 40));
                    g.fillRect(0, 0, 800, 300);
                    int nonNull = 0;
                    for (int i = 0; i < 7; i++) {
                        Tile t = new Tile(i + 1,
                                new FaceTile(Side.TOP, i % 7),
                                new FaceTile(Side.BOTTOM, (i * 2) % 7),
                                Orientation.VERTICAL);
                        TileRenderer.paintTile(g, new Rectangle(20 + i * 60, 120, 44, 78), t,
                                true, false, i == 3, i == 3);
                        if (t.getId() != null) {
                            nonNull++;
                        }
                    }
                    TileRenderer.paintTile(g, new Rectangle(500, 130, 70, 36), 6, 6,
                            false, false, false, true);
                    TileRenderer.paintTile(g, new Rectangle(600, 130, 70, 36), 0, 1,
                            false, true, false, false);
                    check(nonNull == 7, "7 fichas sinteticas creadas");
                } finally {
                    g.dispose();
                }
                int colored = 0;
                for (int y = 0; y < canvas.getHeight(); y += 4) {
                    for (int x = 0; x < canvas.getWidth(); x += 4) {
                        if (canvas.getRGB(x, y) != new Color(20, 60, 40).getRGB()) {
                            colored++;
                        }
                    }
                }
                check(colored > 0, "El canvas headless contiene pixeles dibujados");
                rendered[0] = 7;
            } catch (Throwable t) {
                error[0] = t;
            }
        });
        if (error[0] != null) {
            throw new AssertionError("Fallo en EDT: " + error[0].getMessage(), error[0]);
        }
        eqInt(7, rendered[0], "Se renderizaron 7 fichas en headless");
    }
}
