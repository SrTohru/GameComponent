package org.itson.game;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.itson.enums.ImagesSourcers;

/**
 * Pruebas sin JUnit de LobbySetup (logica pura, sin instanciar ventanas).
 */
public class LobbySetupSelfTest {

    private static int pruebas = 0;
    private static final List<String> fallos = new ArrayList<>();

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        try {
            testAvataresDisponibles();
            testCantidadesValidas();
            testOrdenEstable();
            testAvatarDesconocidoONull();
            testCantidadesInvalidas();
            testClavesEnImagesSourcers();
            testDescribePlayers();
        } catch (Throwable t) {
            fallos.add("Excepcion inesperada: " + t);
        }
        if (!fallos.isEmpty()) {
            System.out.println("FALLARON " + fallos.size() + " comprobaciones de " + pruebas + ":");
            for (String fallo : fallos) {
                System.out.println("  - " + fallo);
            }
            System.exit(1);
        }
        System.out.println("OK: " + pruebas + " pruebas");
    }

    private static void check(boolean condicion, String mensaje) {
        pruebas++;
        if (!condicion) {
            fallos.add(mensaje);
        }
    }

    private static void assertTrue(boolean condicion, String mensaje) {
        check(condicion, mensaje);
    }

    private static void assertEquals(Object esperado, Object actual, String mensaje) {
        check(esperado == null ? actual == null : esperado.equals(actual),
                mensaje + " (esperado=" + esperado + ", actual=" + actual + ")");
    }

    private static void testAvataresDisponibles() {
        List<String> avatares = LobbySetup.availableAvatars();
        assertEquals(8, avatares.size(), "availableAvatars debe devolver 8 avatares");
        assertEquals(avatares.size(), new HashSet<>(avatares).size(), "availableAvatars sin duplicados");
        for (String key : GameSession.getInstance().getAllAvatarKeys()) {
            check(avatares.contains(key), "availableAvatars debe contener " + key);
        }
    }

    private static void testCantidadesValidas() {
        for (int cantidad : new int[]{2, 3, 4}) {
            String first = "La_dama";
            List<PlayerProfile> profiles = LobbySetup.buildProfiles(first, cantidad);
            assertEquals(cantidad, profiles.size(), "tamano para " + cantidad + " jugadores");
            assertEquals(first, profiles.get(0).getAvatarKey(), "primer avatar respetado para " + cantidad);
            assertEquals(first, profiles.get(0).getName(), "nombre del jugador 1 para " + cantidad);

            Set<String> avataresVistos = new HashSet<>();
            Set<String> nombresVistos = new HashSet<>();
            List<String> clavesValidas = Arrays.asList(ImagesSourcers.getAvatarKeys());
            for (PlayerProfile profile : profiles) {
                check(profile != null, "perfil no nulo para " + cantidad);
                check(profile.getAvatarKey() != null && !profile.getAvatarKey().isEmpty(),
                        "avatar no vacio para " + cantidad);
                check(profile.getName() != null && !profile.getName().isEmpty(),
                        "nombre no vacio para " + cantidad);
                check(clavesValidas.contains(profile.getAvatarKey()),
                        "avatar valido para " + cantidad + ": " + profile.getAvatarKey());
                check(avataresVistos.add(profile.getAvatarKey()),
                        "avatares distintos para " + cantidad + " (repetido: " + profile.getAvatarKey() + ")");
                check(nombresVistos.add(profile.getName()),
                        "nombres distintos para " + cantidad + " (repetido: " + profile.getName() + ")");
                assertEquals(profile.getAvatarKey(), profile.getName(),
                        "nombre = avatarKey para " + profile.getAvatarKey());
            }
        }
    }

    private static void testOrdenEstable() {
        assertEquals(Arrays.asList("El_Gallo", "La_dama", "La_chalupa", "El_diablito"),
                clavesDe(LobbySetup.buildProfiles("El_Gallo", 4)), "orden estable con El_Gallo");
        assertEquals(Arrays.asList("La_dama", "El_Gallo", "La_chalupa", "El_diablito"),
                clavesDe(LobbySetup.buildProfiles("La_dama", 4)), "orden estable con La_dama");
        assertEquals(Arrays.asList("El_Valiente", "El_Gallo"),
                clavesDe(LobbySetup.buildProfiles("El_Valiente", 2)), "orden estable con 2 jugadores");
    }

    private static List<String> clavesDe(List<PlayerProfile> profiles) {
        List<String> claves = new ArrayList<>();
        for (PlayerProfile profile : profiles) {
            claves.add(profile.getAvatarKey());
        }
        return claves;
    }

    private static void testAvatarDesconocidoONull() {
        String primerAvatar = ImagesSourcers.getAvatarKeys()[0];
        assertEquals(primerAvatar, LobbySetup.normalizeAvatarKey(null), "normalizeAvatarKey(null)");
        assertEquals(primerAvatar, LobbySetup.normalizeAvatarKey("No_Existe"), "normalizeAvatarKey(desconocido)");
        assertEquals("El_sol", LobbySetup.normalizeAvatarKey("El_sol"), "normalizeAvatarKey(valido)");

        for (String raro : new String[]{null, "No_Existe", "", "el_gallo"}) {
            List<PlayerProfile> profiles = LobbySetup.buildProfiles(raro, 3);
            assertEquals(3, profiles.size(), "tamano con avatar invalido (" + raro + ")");
            assertEquals(primerAvatar, profiles.get(0).getAvatarKey(),
                    "avatar invalido (" + raro + ") cae al primer avatar");
            assertEquals(primerAvatar, profiles.get(0).getName(),
                    "nombre con avatar invalido (" + raro + ") cae al primer avatar");
            Set<String> claves = new HashSet<>();
            for (PlayerProfile profile : profiles) {
                check(claves.add(profile.getAvatarKey()),
                        "sin avatares repetidos con avatar invalido (" + raro + ")");
                check(Arrays.asList(ImagesSourcers.getAvatarKeys()).contains(profile.getAvatarKey()),
                        "avatar valido con avatar invalido (" + raro + ")");
            }
        }
    }

    private static void testCantidadesInvalidas() {
        for (int cantidad : new int[]{-1, 0, 1, 5, 8}) {
            boolean lanzo = false;
            try {
                LobbySetup.buildProfiles("El_Gallo", cantidad);
            } catch (IllegalArgumentException ex) {
                lanzo = true;
            }
            check(lanzo, "cantidad " + cantidad + " debe lanzar IllegalArgumentException");
        }
        boolean lanzoConNull = false;
        try {
            LobbySetup.buildProfiles(null, 1);
        } catch (IllegalArgumentException ex) {
            lanzoConNull = true;
        }
        check(lanzoConNull, "cantidad 1 con avatar null debe lanzar IllegalArgumentException");
    }

    private static void testClavesEnImagesSourcers() {
        String[] keys = ImagesSourcers.getAvatarKeys();
        assertEquals(8, keys.length, "ImagesSourcers expone 8 avatares");
        List<String> avatares = LobbySetup.availableAvatars();
        Set<String> rutas = new HashSet<>();
        for (String key : keys) {
            check(avatares.contains(key), "La clave " + key + " existe en availableAvatars");
            String ruta = ImagesSourcers.getAvatarResourcePath(key);
            check(ruta != null && ruta.startsWith("/avatars/"), "Ruta classpath valida para " + key + ": " + ruta);
            check(rutas.add(ruta), "Ruta unica para " + key);
            check(LobbySetupSelfTest.class.getResource(ruta) != null,
                    "Recurso de avatar presente en classpath: " + ruta);
        }
        List<PlayerProfile> profiles = LobbySetup.buildProfiles("El_borracho", 4);
        for (PlayerProfile profile : profiles) {
            check(Arrays.asList(keys).contains(profile.getAvatarKey()),
                    "buildProfiles usa claves de ImagesSourcers: " + profile.getAvatarKey());
            check(LobbySetupSelfTest.class.getResource(profile.getAvatarResourcePath()) != null,
                    "El recurso del perfil existe: " + profile.getAvatarResourcePath());
        }
    }

    private static void testDescribePlayers() {
        List<PlayerProfile> profiles = LobbySetup.buildProfiles("El_Gallo", 4);
        String texto = LobbySetup.describePlayers(profiles);
        String[] lineas = texto.split("\\n");
        assertEquals(4, lineas.length, "describePlayers genera 4 lineas");
        assertEquals("1. El_Gallo (Tú)", lineas[0], "primera linea marca al jugador 1 como Tú");
        assertEquals("2. La_dama", lineas[1], "segunda linea");
        assertEquals("3. La_chalupa", lineas[2], "tercera linea");
        assertEquals("4. El_diablito", lineas[3], "cuarta linea");

        String textoDos = LobbySetup.describePlayers(LobbySetup.buildProfiles("El_sol", 2));
        assertEquals(2, textoDos.split("\\n").length, "describePlayers con 2 jugadores");
        assertTrue(textoDos.startsWith("1. El_sol (Tú)\n2. "), "formato con 2 jugadores: " + textoDos);

        assertEquals("", LobbySetup.describePlayers(null), "describePlayers(null) devuelve vacio");
        assertEquals("", LobbySetup.describePlayers(new ArrayList<>()), "describePlayers(vacio) devuelve vacio");
    }
}
