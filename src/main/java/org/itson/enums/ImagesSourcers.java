package org.itson.enums;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.ImageIcon;

/**
 * Rutas de recursos (classpath) y utilidades de carga de imagenes.
 */
public class ImagesSourcers {

    private static final String TILE_FACE_PREFIX = "/tiles/Face-Tile-Vaue-";
    private static final String SOURCE_IMAGE_TILE_BACK = "/tiles/Mitad-ficha-atras.png";
    private static final String SOURCE_IMAGE_BOARD = "/match/Tablero.jpeg";
    private static final String SOURCE_IMAGE_POOL = "/match/pozo.jpg";
    private static final String SOURCE_IMAGE_FONDO_MATCH = "/match/Fondo.jpeg";
    private static final String SOURCE_IMAGE_PAUSA = "/match/Pausa.jpg";

    private static final String AVATAR_EL_GALLO = "/avatars/El_Gallo.jpg";
    private static final String AVATAR_LA_DAMA = "/avatars/La_dama.jpg";
    private static final String AVATAR_LA_CHALUPA = "/avatars/La_chalupa.jpg";
    private static final String AVATAR_EL_DIABLITO = "/avatars/El_diablo.jpg";
    private static final String AVATAR_EL_SOL = "/avatars/El_sol.jpg";
    private static final String AVATAR_EL_BORRACHO = "/avatars/El_borracho.jpg";
    private static final String AVATAR_EL_APACHE = "/avatars/El_apache.jpg";
    private static final String AVATAR_EL_VALIENTE = "/avatars/El_Valiente.jpg";

    private static final String[] AVATAR_KEYS = {
        "El_Gallo", "La_dama", "La_chalupa", "El_diablito",
        "El_sol", "El_borracho", "El_apache", "El_Valiente"
    };

    public static String getSOURCE_IMAGE_TILE_FACE(int value) {
        return TILE_FACE_PREFIX + value + ".png";
    }

    public static String getSOURCE_IMAGE_TILE_FACE_0() { return getSOURCE_IMAGE_TILE_FACE(0); }
    public static String getSOURCE_IMAGE_TILE_FACE_1() { return getSOURCE_IMAGE_TILE_FACE(1); }
    public static String getSOURCE_IMAGE_TILE_FACE_2() { return getSOURCE_IMAGE_TILE_FACE(2); }
    public static String getSOURCE_IMAGE_TILE_FACE_3() { return getSOURCE_IMAGE_TILE_FACE(3); }
    public static String getSOURCE_IMAGE_TILE_FACE_4() { return getSOURCE_IMAGE_TILE_FACE(4); }
    public static String getSOURCE_IMAGE_TILE_FACE_5() { return getSOURCE_IMAGE_TILE_FACE(5); }
    public static String getSOURCE_IMAGE_TILE_FACE_6() { return getSOURCE_IMAGE_TILE_FACE(6); }

    public static String getSOURCE_IMAGE_TILE_BACK() { return SOURCE_IMAGE_TILE_BACK; }
    public static String getSOURCE_IMAGE_BOARD() { return SOURCE_IMAGE_BOARD; }
    public static String getSOURCE_IMAGE_POOL() { return SOURCE_IMAGE_POOL; }
    public static String getSOURCE_IMAGE_FONDO_MATCH() { return SOURCE_IMAGE_FONDO_MATCH; }
    public static String getSOURCE_IMAGE_PAUSA() { return SOURCE_IMAGE_PAUSA; }

    public static String getSOURCE_IMAGE_AVATAR_El_Gallo() { return AVATAR_EL_GALLO; }
    public static String getSOURCE_IMAGE_AVATAR_La_dama() { return AVATAR_LA_DAMA; }
    public static String getSOURCE_IMAGE_AVATAR_La_chalupa() { return AVATAR_LA_CHALUPA; }
    public static String getSOURCE_IMAGE_AVATAR_El_diablito() { return AVATAR_EL_DIABLITO; }
    public static String getSOURCE_IMAGE_AVATAR_El_sol() { return AVATAR_EL_SOL; }
    public static String getSOURCE_IMAGE_AVATAR_El_borracho() { return AVATAR_EL_BORRACHO; }
    public static String getSOURCE_IMAGE_AVATAR_El_apache() { return AVATAR_EL_APACHE; }
    public static String getSOURCE_IMAGE_AVATAR_El_Valiente() { return AVATAR_EL_VALIENTE; }

    public static String[] getAvatarKeys() {
        return AVATAR_KEYS.clone();
    }

    public static String getAvatarResourcePath(String avatarKey) {
        if (avatarKey == null) {
            return AVATAR_EL_GALLO;
        }
        switch (avatarKey) {
            case "La_dama": return AVATAR_LA_DAMA;
            case "La_chalupa": return AVATAR_LA_CHALUPA;
            case "El_diablito": return AVATAR_EL_DIABLITO;
            case "El_sol": return AVATAR_EL_SOL;
            case "El_borracho": return AVATAR_EL_BORRACHO;
            case "El_apache": return AVATAR_EL_APACHE;
            case "El_Valiente": return AVATAR_EL_VALIENTE;
            case "El_Gallo":
            default: return AVATAR_EL_GALLO;
        }
    }

    public static BufferedImage loadImage(String resourcePath) {
        if (resourcePath == null) {
            return null;
        }
        try (InputStream in = ImagesSourcers.class.getResourceAsStream(resourcePath)) {
            if (in == null) {
                return null;
            }
            return ImageIO.read(in);
        } catch (Exception ex) {
            return null;
        }
    }

    public static ImageIcon loadIcon(String resourcePath) {
        BufferedImage image = loadImage(resourcePath);
        return image == null ? null : new ImageIcon(image);
    }
}
