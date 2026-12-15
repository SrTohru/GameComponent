package org.itson;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.ImageIcon;
import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.Orientation;
import org.itson.domaincomponent.enums.Side;
import org.itson.enums.ImagesSourcers;
import org.itson.game.GameSession;
import org.itson.game.PlayerProfile;
import org.itson.mvc.tile.TileRenderer;

/**
 * Pruebas de las APIs estables de presentacion: GameSession, PlayerProfile,
 * ImagesSourcers y TileRenderer. No depende de vistas ni de APIs de UI que
 * cambian con el refactor MVC.
 */
public class CoreSessionAndResourcesSelfTest {

    private static int passed = 0;
    private static int failed = 0;

    private interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        run("GameSession singleton, valores por defecto, set/get, reset y 8 avatares", CoreSessionAndResourcesSelfTest::testGameSession);
        run("PlayerProfile nombre, avatarKey y ruta de avatar", CoreSessionAndResourcesSelfTest::testPlayerProfile);
        run("ImagesSourcers carga recursos clave del classpath", CoreSessionAndResourcesSelfTest::testResources);
        run("ImagesSourcers carga los 8 avatares via getAvatarResourcePath", CoreSessionAndResourcesSelfTest::testAvatars);
        run("TileRenderer.paintTile con valores 0..6, orientaciones y banderas", CoreSessionAndResourcesSelfTest::testTileRenderer);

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

    private static BufferedImage requireImage(String path, String ctx) {
        check(path != null && !path.isEmpty(), ctx + ": ruta no nula");
        BufferedImage img = ImagesSourcers.loadImage(path);
        check(img != null, ctx + ": loadImage devolvio null para " + path);
        check(img.getWidth() > 0 && img.getHeight() > 0, ctx + ": dimensiones > 0 para " + path);
        return img;
    }

    private static void testGameSession() {
        GameSession session = GameSession.getInstance();
        check(session != null, "GameSession.getInstance no nulo");
        check(session == GameSession.getInstance(), "GameSession debe ser singleton");
        session.reset();

        eqInt(7, session.getTilesPerPlayer(), "tilesPerPlayer por defecto 7");
        check(session.getProfiles() != null && session.getProfiles().isEmpty(), "profiles vacios tras reset");
        eqInt(0, session.getPlayerCount(), "playerCount 0 tras reset");
        check(session.getSelectedAvatarKey() != null && !session.getSelectedAvatarKey().isEmpty(),
                "avatar por defecto no vacio");

        session.setSelectedAvatarKey("La_dama");
        eq("La_dama", session.getSelectedAvatarKey(), "set/get selectedAvatarKey");

        List<PlayerProfile> profiles = new ArrayList<>();
        profiles.add(new PlayerProfile("El_Gallo"));
        profiles.add(new PlayerProfile("Ana", "La_chalupa"));
        profiles.add(new PlayerProfile("Luis", "El_sol"));
        session.setProfiles(profiles);
        eqInt(3, session.getPlayerCount(), "playerCount tras setProfiles");
        eqInt(3, session.getProfiles().size(), "profiles tras setProfiles");
        eq("El_Gallo", session.getProfiles().get(0).getName(), "perfil 0");
        eq("La_chalupa", session.getProfiles().get(1).getAvatarKey(), "perfil 1 avatar");
        eq("Luis", session.getProfiles().get(2).getName(), "perfil 2 nombre");

        session.setTilesPerPlayer(5);
        eqInt(5, session.getTilesPerPlayer(), "set/get tilesPerPlayer");

        List<String> keys = session.getAllAvatarKeys();
        eqInt(8, keys.size(), "getAllAvatarKeys devuelve 8 claves");
        Set<String> expected = new HashSet<>(Arrays.asList(
                "El_Gallo", "La_dama", "La_chalupa", "El_diablito",
                "El_sol", "El_borracho", "El_apache", "El_Valiente"));
        eq(expected, new HashSet<>(keys), "getAllAvatarKeys contiene las 8 claves de PlayerNames");
        eqInt(8, new HashSet<>(keys).size(), "claves de avatar sin duplicados");

        session.reset();
        eqInt(7, session.getTilesPerPlayer(), "reset restaura tilesPerPlayer 7");
        check(session.getProfiles().isEmpty(), "reset vacia profiles");
        eqInt(0, session.getPlayerCount(), "reset deja playerCount 0");
        eq("El_Gallo", session.getSelectedAvatarKey(), "reset restaura avatar por defecto");
        eqInt(8, session.getAllAvatarKeys().size(), "getAllAvatarKeys sigue devolviendo 8 tras reset");
    }

    private static void testPlayerProfile() {
        PlayerProfile p = new PlayerProfile("Ana", "El_Gallo");
        eq("Ana", p.getName(), "getName");
        eq("El_Gallo", p.getAvatarKey(), "getAvatarKey");
        eq(ImagesSourcers.getAvatarResourcePath("El_Gallo"), p.getAvatarResourcePath(),
                "getAvatarResourcePath delega en ImagesSourcers");
        requireImage(p.getAvatarResourcePath(), "avatar de Ana");

        PlayerProfile onlyKey = new PlayerProfile("La_dama");
        eq("La_dama", onlyKey.getName(), "constructor con solo avatar usa name=avatarKey");
        eq("La_dama", onlyKey.getAvatarKey(), "constructor con solo avatar guarda avatarKey");
        eq(ImagesSourcers.getAvatarResourcePath("La_dama"), onlyKey.getAvatarResourcePath(),
                "ruta de avatar por clave");
        requireImage(onlyKey.getAvatarResourcePath(), "avatar La_dama");

        PlayerProfile diablito = new PlayerProfile("El_diablito");
        eq("/avatars/El_diablo.jpg", diablito.getAvatarResourcePath(),
                "El_diablito mapea a /avatars/El_diablo.jpg");
        requireImage(diablito.getAvatarResourcePath(), "avatar El_diablito");
    }

    private static void testResources() {
        // Caras de ficha 0..6
        for (int v = 0; v <= 6; v++) {
            String expectedPath = "/tiles/Face-Tile-Vaue-" + v + ".png";
            eq(expectedPath, ImagesSourcers.getSOURCE_IMAGE_TILE_FACE(v),
                    "getSOURCE_IMAGE_TILE_FACE(" + v + ")");
            requireImage(expectedPath, "cara de ficha " + v);
            requireImage(ImagesSourcers.getSOURCE_IMAGE_TILE_FACE(v), "cara de ficha via getter " + v);
        }
        eq("/tiles/Face-Tile-Vaue-0.png", ImagesSourcers.getSOURCE_IMAGE_TILE_FACE_0(), "getter cara 0");
        eq("/tiles/Face-Tile-Vaue-1.png", ImagesSourcers.getSOURCE_IMAGE_TILE_FACE_1(), "getter cara 1");
        eq("/tiles/Face-Tile-Vaue-2.png", ImagesSourcers.getSOURCE_IMAGE_TILE_FACE_2(), "getter cara 2");
        eq("/tiles/Face-Tile-Vaue-3.png", ImagesSourcers.getSOURCE_IMAGE_TILE_FACE_3(), "getter cara 3");
        eq("/tiles/Face-Tile-Vaue-4.png", ImagesSourcers.getSOURCE_IMAGE_TILE_FACE_4(), "getter cara 4");
        eq("/tiles/Face-Tile-Vaue-5.png", ImagesSourcers.getSOURCE_IMAGE_TILE_FACE_5(), "getter cara 5");
        eq("/tiles/Face-Tile-Vaue-6.png", ImagesSourcers.getSOURCE_IMAGE_TILE_FACE_6(), "getter cara 6");

        // Recursos clave del juego
        eq("/tiles/Mitad-ficha-atras.png", ImagesSourcers.getSOURCE_IMAGE_TILE_BACK(), "ruta dorso de ficha");
        eq("/match/Tablero.jpeg", ImagesSourcers.getSOURCE_IMAGE_BOARD(), "ruta tablero");
        eq("/match/Fondo.jpeg", ImagesSourcers.getSOURCE_IMAGE_FONDO_MATCH(), "ruta fondo de match");
        eq("/match/pozo.jpg", ImagesSourcers.getSOURCE_IMAGE_POOL(), "ruta pozo");
        eq("/match/Pausa.jpg", ImagesSourcers.getSOURCE_IMAGE_PAUSA(), "ruta pausa");

        requireImage(ImagesSourcers.getSOURCE_IMAGE_TILE_BACK(), "dorso de ficha");
        requireImage("/tiles/Mitad-ficha-atras.png", "dorso literal");
        requireImage(ImagesSourcers.getSOURCE_IMAGE_BOARD(), "tablero");
        requireImage("/match/Tablero.jpeg", "tablero literal");
        requireImage(ImagesSourcers.getSOURCE_IMAGE_FONDO_MATCH(), "fondo de match");
        requireImage("/match/Fondo.jpeg", "fondo literal");
        requireImage(ImagesSourcers.getSOURCE_IMAGE_POOL(), "pozo");
        requireImage("/match/pozo.jpg", "pozo literal");
        requireImage(ImagesSourcers.getSOURCE_IMAGE_PAUSA(), "pausa");
        requireImage("/match/Pausa.jpg", "pausa literal");

        ImageIcon icon = ImagesSourcers.loadIcon(ImagesSourcers.getSOURCE_IMAGE_TILE_BACK());
        check(icon != null, "loadIcon no nulo para dorso");
        check(icon.getIconWidth() > 0 && icon.getIconHeight() > 0, "loadIcon con dimensiones > 0");

    }

    private static void testAvatars() {
        String[][] expected = {
            {"El_Gallo", "/avatars/El_Gallo.jpg"},
            {"La_dama", "/avatars/La_dama.jpg"},
            {"La_chalupa", "/avatars/La_chalupa.jpg"},
            {"El_diablito", "/avatars/El_diablo.jpg"},
            {"El_sol", "/avatars/El_sol.jpg"},
            {"El_borracho", "/avatars/El_borracho.jpg"},
            {"El_apache", "/avatars/El_apache.jpg"},
            {"El_Valiente", "/avatars/El_Valiente.jpg"}
        };
        Set<String> seen = new HashSet<>();
        for (String[] pair : expected) {
            String key = pair[0];
            String path = pair[1];
            String actualPath = ImagesSourcers.getAvatarResourcePath(key);
            eq(path, actualPath, "getAvatarResourcePath(" + key + ")");
            check(seen.add(actualPath), "Ruta de avatar unica para " + key);
            requireImage(actualPath, "avatar " + key);
            ImageIcon icon = ImagesSourcers.loadIcon(actualPath);
            check(icon != null && icon.getIconWidth() > 0 && icon.getIconHeight() > 0,
                    "loadIcon avatar " + key);
        }
        eqInt(8, seen.size(), "8 avatares distintos");
        eqInt(8, ImagesSourcers.getAvatarKeys().length, "ImagesSourcers.getAvatarKeys devuelve 8");
        for (String key : GameSession.getInstance().getAllAvatarKeys()) {
            requireImage(ImagesSourcers.getAvatarResourcePath(key), "avatar de getAllAvatarKeys " + key);
        }
    }

    private static BufferedImage newCanvas(int w, int h) {
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setColor(new Color(0, 0, 0, 0));
        g.fillRect(0, 0, w, h);
        g.dispose();
        return img;
    }

    private static int countOpaquePixels(BufferedImage img) {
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

    private static int countDistinctColors(BufferedImage img) {
        Set<Integer> colors = new HashSet<>();
        for (int y = 0; y < img.getHeight(); y++) {
            for (int x = 0; x < img.getWidth(); x++) {
                int argb = img.getRGB(x, y);
                if ((argb >>> 24) != 0) {
                    colors.add(argb);
                }
            }
        }
        return colors.size();
    }

    private static void testTileRenderer() {
        int[] widths = {44, 70, 56, 92};
        int[] heights = {78, 36, 92, 56};
        for (int v1 = 0; v1 <= 6; v1++) {
            for (int v2 = 0; v2 <= 6; v2++) {
                for (boolean vertical : new boolean[]{true, false}) {
                    for (int flags = 0; flags < 8; flags++) {
                        boolean faceDown = (flags & 1) != 0;
                        boolean selected = (flags & 2) != 0;
                        boolean playable = (flags & 4) != 0;
                        int w = vertical ? widths[0] : widths[1];
                        int h = vertical ? heights[0] : heights[1];
                        BufferedImage img = newCanvas(w, h);
                        Graphics2D g = img.createGraphics();
                        try {
                            TileRenderer.paintTile(g, new Rectangle(0, 0, w, h),
                                    v1, v2, vertical, faceDown, selected, playable);
                        } catch (Throwable t) {
                            throw new AssertionError("paintTile lanzo excepcion para " + v1 + "|" + v2
                                    + " vertical=" + vertical + " faceDown=" + faceDown
                                    + " selected=" + selected + " playable=" + playable + ": " + t, t);
                        } finally {
                            g.dispose();
                        }
                        check(countOpaquePixels(img) > 0,
                                "paintTile no dibujo pixeles (" + v1 + "|" + v2 + ", vertical=" + vertical + ")");
                        if (!faceDown) {
                            check(countDistinctColors(img) >= 2,
                                    "paintTile boca arriba debe tener varios colores (" + v1 + "|" + v2 + ")");
                        }
                    }
                }
            }
        }

        // Sobrecarga que recibe Tile, en varios tamanos
        int[][] sizes = {{44, 78}, {70, 36}, {56, 92}, {92, 56}};
        Tile tile = new Tile(1, new FaceTile(Side.TOP, 6), new FaceTile(Side.BOTTOM, 4), Orientation.VERTICAL);
        for (int[] size : sizes) {
            BufferedImage img = newCanvas(size[0], size[1]);
            Graphics2D g = img.createGraphics();
            try {
                TileRenderer.paintTile(g, new Rectangle(0, 0, size[0], size[1]), tile,
                        size[1] > size[0], false, false, true);
            } finally {
                g.dispose();
            }
            check(countOpaquePixels(img) > 0, "paintTile(Tile) dibujo pixeles en " + size[0] + "x" + size[1]);
        }

        // Boca abajo vs boca arriba deben producir imagenes distintas
        BufferedImage up = newCanvas(56, 92);
        BufferedImage down = newCanvas(56, 92);
        Graphics2D g1 = up.createGraphics();
        TileRenderer.paintTile(g1, new Rectangle(0, 0, 56, 92), 3, 5, true, false, false, false);
        g1.dispose();
        Graphics2D g2 = down.createGraphics();
        TileRenderer.paintTile(g2, new Rectangle(0, 0, 56, 92), 3, 5, true, true, false, false);
        g2.dispose();
        boolean different = false;
        for (int y = 0; y < 92 && !different; y++) {
            for (int x = 0; x < 56; x++) {
                if (up.getRGB(x, y) != down.getRGB(x, y)) {
                    different = true;
                    break;
                }
            }
        }
        check(different, "faceDown debe cambiar el dibujo respecto a boca arriba");
    }
}
