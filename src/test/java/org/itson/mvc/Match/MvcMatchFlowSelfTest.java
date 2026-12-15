package org.itson.mvc.Match;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.FaceTile;
import org.itson.domaincomponent.domain.Player;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;
import org.itson.domaincomponent.enums.Orientation;
import org.itson.domaincomponent.enums.Side;
import org.itson.enums.ImagesSourcers;
import org.itson.game.GameSession;
import org.itson.game.LobbySetup;
import org.itson.game.PlayerProfile;
import org.itson.mvc.AvatarSelection.AvatarSelectionModel;
import org.itson.mvc.Lobby.LobbyModel;

/**
 * Pruebas headless (sin JFrame) de MatchModel con 2, 3 y 4 perfiles,
 * mensajes/estados, MatchResultData, y de LobbyModel + AvatarSelectionModel +
 * LobbySetup juntos.
 */
public class MvcMatchFlowSelfTest {

    private static int passed = 0;
    private static int failed = 0;

    private static int fullGames = 0;
    private static int fullDraws = 0;
    private static int fullPasses = 0;

    private interface TestCase {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        run("MatchModel: partidas completas con 2, 3 y 4 perfiles", MvcMatchFlowSelfTest::testFullGames);
        run("MatchModel: comer, pasar, mensajes y validaciones de estado", MvcMatchFlowSelfTest::testForcedDrawPassAndMessages);
        run("MatchModel: configuraciones invalidas de perfiles", MvcMatchFlowSelfTest::testInvalidConfigurations);
        run("AvatarSelectionModel + LobbyModel + LobbySetup (2-4 perfiles, avatares distintos)", MvcMatchFlowSelfTest::testLobbyAndAvatarSelection);

        if (failed > 0) {
            System.err.println("FALLARON " + failed + " de " + (passed + failed) + " pruebas.");
            System.exit(1);
        }
        System.out.println("Partidas completas MatchModel: " + fullGames + " (comidas=" + fullDraws
                + ", pases=" + fullPasses + ")");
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

    private static <T extends Throwable> T expectThrows(Class<T> type, Runnable action, String message) {
        try {
            action.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return type.cast(t);
            }
            throw new AssertionError(message + " (excepcion inesperada: " + t + ")", t);
        }
        throw new AssertionError(message + " (no se lanzo " + type.getSimpleName() + ")");
    }

    private static Tile tile(int id, int a, int b) {
        return new Tile(id, new FaceTile(Side.TOP, a), new FaceTile(Side.BOTTOM, b), Orientation.VERTICAL);
    }

    private static List<PlayerProfile> profiles(int count) {
        String[] names = {"Ana", "Luis", "Mia", "Tono"};
        String[] keys = {"El_Gallo", "La_dama", "La_chalupa", "El_diablito"};
        List<PlayerProfile> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            list.add(new PlayerProfile(names[i], keys[i]));
        }
        return list;
    }

    private static void setHand(Player p, Tile... tiles) throws Exception {
        p.deleteAllTiles();
        for (Tile t : tiles) {
            p.addTile(t);
        }
    }

    private static Player other(MatchModel model, Player p) {
        for (Player x : model.getPlayers()) {
            if (x != p) {
                return x;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------
    // Partidas completas con MatchModel
    // ------------------------------------------------------------------
    private static void testFullGames() throws Exception {
        Random rnd = new Random(20261215L);
        for (int n = 2; n <= 4; n++) {
            for (int game = 0; game < 2; game++) {
                List<PlayerProfile> profs = profiles(n);
                MatchModel model = new MatchModel(profs, 7);
                checkInitialModel(model, profs, n, 28 - 7 * n);
                playFullGame(model, n, game, rnd);
                validateFinishedModel(model, profs, "MatchModel " + n + " jugadores partida " + game);
                fullGames++;
            }
        }
        check(fullGames == 6, "Se jugaron 6 partidas completas");
        check(fullDraws > 0, "Debe haberse ejercitado draw() en las partidas completas");
        check(fullPasses > 0, "Debe haberse ejercitado pass() en las partidas completas");
    }

    private static void checkInitialModel(MatchModel model, List<PlayerProfile> profs, int n, int expectedPool) {
        check(model.getMatch() != null, "getMatch no nulo");
        check(model.getPlayers() != null && model.getPlayers().length == n, "Numero de jugadores " + n);
        eqInt(n, model.getProfiles().size(), "getProfiles tamano");
        for (int i = 0; i < n; i++) {
            Player p = model.getPlayers()[i];
            check(p != null, "Jugador no nulo");
            eq(profs.get(i).getName(), p.getName(), "Nombre del jugador " + i);
            eqInt(7, p.getTiles().size(), "7 fichas repartidas al jugador " + i);
            check(model.getProfile(p) == profs.get(i), "getProfile asocia el perfil correcto");
        }
        eqInt(expectedPool, model.getPool().size(), "Tamano del pozo inicial");
        check((model.getPool().size() == 0) == (expectedPool == 0), "Pozo vacio coherente con el tamano");
        check(model.getBoard() != null && model.getBoard().isEmpty(), "Tablero vacio al iniciar");
        check(model.getCurrentPlayer() != null, "Jugador actual no nulo");
        check(model.getCurrentPlayer() == model.getMatch().getCurrentPlayer(), "getCurrentPlayer delega en Match");
        check(model.getSelectedTile() == null, "Sin ficha seleccionada al iniciar");
        check(!model.isFinished(), "Partida no terminada al iniciar");
        check(!model.isBlocked(), "Partida no bloqueada al iniciar");
        eq("", model.getStatusMessage(), "Mensaje de estado inicial vacio");
        check(model.hasPlayableTile(model.getCurrentPlayer()), "Con tablero vacio hay ficha jugable");
    }

    private static void playFullGame(MatchModel model, int n, int game, Random rnd) throws Exception {
        int moves = 0;
        final int maxMoves = 1000;
        while (!model.isFinished() && moves < maxMoves) {
            Player current = model.getCurrentPlayer();
            check(current != null, "Jugador actual no nulo durante la partida");
            Board board = model.getBoard();
            List<Tile> playable = new ArrayList<>();
            for (Tile t : current.getTiles()) {
                if (board.isEmpty() || board.canPlace(t)) {
                    playable.add(t);
                }
            }
            boolean canPlay = !playable.isEmpty();
            check(model.hasPlayableTile(current) == canPlay, "hasPlayableTile coherente con las fichas jugables");
            check(model.canDraw() == (!canPlay && !model.getPool().isPoolEmpty()), "canDraw coherente");
            check(model.canPass() == (!canPlay && model.getPool().isPoolEmpty()), "canPass coherente");

            if (canPlay) {
                Tile chosen = playable.get(rnd.nextInt(playable.size()));
                List<BoardSide> sides = new ArrayList<>();
                if (board.isEmpty()) {
                    sides.add(BoardSide.LEFT);
                    sides.add(BoardSide.RIGHT);
                } else {
                    if (board.canPlaceLeft(chosen)) {
                        sides.add(BoardSide.LEFT);
                    }
                    if (board.canPlaceRight(chosen)) {
                        sides.add(BoardSide.RIGHT);
                    }
                }
                check(!sides.isEmpty(), "Ficha jugable con al menos un lado valido");
                BoardSide side = sides.get(rnd.nextInt(sides.size()));
                int curIndex = model.getMatch().getCurrentPlayerIndex();
                int handBefore = current.getTiles().size();
                int boardBefore = board.getTiles().size();
                int poolBefore = model.getPool().size();

                model.selectTile(chosen);
                check(model.getSelectedTile() == chosen, "selectTile guarda la ficha");
                boolean ok = model.playSelected(side);
                check(ok, "playSelected devuelve true para jugada valida");
                check(model.getSelectedTile() == null, "Seleccion se limpia tras jugar");
                String msg = model.getStatusMessage();
                check(msg != null && !msg.isEmpty(), "Mensaje tras jugar no vacio");
                eqInt(handBefore - 1, current.getTiles().size(), "Mano decrece al jugar");
                eqInt(boardBefore + 1, board.getTiles().size(), "Tablero crece al jugar");
                eqInt(poolBefore, model.getPool().size(), "Pozo no cambia al jugar");
                if (model.isFinished()) {
                    check(msg.contains("gana") || msg.contains("Dominó"), "Mensaje de victoria: " + msg);
                } else {
                    check(msg.contains("colocó"), "Mensaje de jugada: " + msg);
                    eqInt((curIndex + 1) % n, model.getMatch().getCurrentPlayerIndex(),
                            "Turno avanza tras jugar");
                    check(model.getCurrentPlayer() != current, "Cambia el jugador en turno");
                }
            } else if (model.canDraw()) {
                int curIndex = model.getMatch().getCurrentPlayerIndex();
                int handBefore = current.getTiles().size();
                int poolBefore = model.getPool().size();
                boolean ok = model.draw();
                check(ok, "draw() devuelve true cuando se puede comer");
                fullDraws++;
                eqInt(handBefore + 1, current.getTiles().size(), "Mano crece al comer");
                eqInt(poolBefore - 1, model.getPool().size(), "Pozo decrece al comer");
                check(model.getCurrentPlayer() == current, "Comer no cambia jugador en turno");
                eqInt(curIndex, model.getMatch().getCurrentPlayerIndex(), "Comer no cambia indice de turno");
                String msg = model.getStatusMessage();
                check(msg != null && msg.contains("Comiste"), "Mensaje tras comer: " + msg);
            } else {
                check(model.canPass(), "Sin jugada ni pozo debe poder pasar");
                int curIndex = model.getMatch().getCurrentPlayerIndex();
                boolean ok = model.pass();
                check(ok, "pass() devuelve true cuando se puede pasar");
                fullPasses++;
                String msg = model.getStatusMessage();
                check(msg != null && !msg.isEmpty(), "Mensaje tras pasar no vacio");
                if (model.isFinished()) {
                    check(model.isBlocked(), "Si termina al pasar debe ser tranca");
                    check(msg.contains("Tranca"), "Mensaje de tranca: " + msg);
                } else {
                    check(msg.contains("pasó"), "Mensaje de pase: " + msg);
                    eqInt((curIndex + 1) % n, model.getMatch().getCurrentPlayerIndex(),
                            "Turno avanza tras pasar");
                    check(model.getCurrentPlayer() != current, "Cambia el jugador en turno tras pasar");
                }
            }
            moves++;
        }
        check(model.isFinished(), "La partida debe terminar en menos de " + maxMoves + " movimientos");
        check(moves > 0 && moves < maxMoves, "Limite de movimientos razonable");
    }

    private static MatchResultData buildResultData(MatchModel model) {
        List<String> winnerNames = new ArrayList<>();
        List<Player> winners = model.getWinners();
        for (Player w : winners) {
            winnerNames.add(w.getName());
        }
        List<MatchResultData.PlayerResult> rows = new ArrayList<>();
        for (Player p : model.getPlayers()) {
            PlayerProfile profile = model.getProfile(p);
            rows.add(new MatchResultData.PlayerResult(
                    p.getName(),
                    profile == null ? null : profile.getAvatarResourcePath(),
                    model.getPlayerPoints(p),
                    p.getTiles().size(),
                    winners.contains(p)));
        }
        return new MatchResultData(model.isBlocked(), winnerNames, model.getWinnerPoints(), rows);
    }

    private static void validateFinishedModel(MatchModel model, List<PlayerProfile> profs, String ctx) {
        check(model.isFinished(), ctx + ": isFinished");
        check(model.getCurrentPlayer() == null, ctx + ": sin jugador actual al terminar");
        List<Player> winners = model.getWinners();
        check(!winners.isEmpty(), ctx + ": ganadores no vacios");
        List<Player> matchWinners = model.getMatch().getWinners();
        eqInt(matchWinners.size(), winners.size(), ctx + ": getWinners delega en Match");
        check(model.getMatch().getWinner() != null, ctx + ": Match tiene ganador");
        check(winners.contains(model.getMatch().getWinner()), ctx + ": getWinner esta entre winners");

        int expectedWinnerPoints = 0;
        int minPips = Integer.MAX_VALUE;
        for (Player p : model.getPlayers()) {
            eqInt(p.getRemainingPips(), model.getPlayerPoints(p), ctx + ": getPlayerPoints = pips restantes");
            if (!winners.contains(p)) {
                expectedWinnerPoints += p.getRemainingPips();
            }
            minPips = Math.min(minPips, p.getRemainingPips());
        }
        eqInt(expectedWinnerPoints, model.getWinnerPoints(), ctx + ": getWinnerPoints suma no ganadores");
        String status = model.getStatusMessage();
        check(status != null && !status.isEmpty(), ctx + ": mensaje final no vacio");
        if (!model.isBlocked()) {
            eqInt(1, winners.size(), ctx + ": un ganador por domino");
            check(winners.get(0).getTiles().isEmpty(), ctx + ": ganador sin fichas");
            check(model.getWinnerPoints() > 0 || allOthersZero(model, winners.get(0)),
                    ctx + ": puntos coherentes");
            check(status.contains("gana") || status.contains("Dominó"), ctx + ": mensaje de domino: " + status);
        } else {
            eqInt(0, model.getPool().size(), ctx + ": pozo vacio en tranca");
            check(status.contains("Tranca"), ctx + ": mensaje de tranca: " + status);
            for (Player p : model.getPlayers()) {
                if (winners.contains(p)) {
                    eqInt(minPips, p.getRemainingPips(), ctx + ": ganador de tranca con minimo de puntos");
                } else {
                    check(p.getRemainingPips() > minPips, ctx + ": no ganador con mas puntos que el minimo");
                }
            }
        }

        // MatchResultData coherente con el modelo
        MatchResultData data = buildResultData(model);
        check(data.isBlocked() == model.isBlocked(), ctx + ": MatchResultData.isBlocked");
        eqInt(winners.size(), data.getWinnerNames().size(), ctx + ": MatchResultData cantidad de ganadores");
        for (int i = 0; i < winners.size(); i++) {
            eq(winners.get(i).getName(), data.getWinnerNames().get(i), ctx + ": nombre de ganador");
        }
        eqInt(model.getWinnerPoints(), data.getWinnerPoints(), ctx + ": MatchResultData.winnerPoints");
        eqInt(model.getPlayers().length, data.getPlayers().size(), ctx + ": MatchResultData filas");
        for (int i = 0; i < model.getPlayers().length; i++) {
            Player p = model.getPlayers()[i];
            MatchResultData.PlayerResult row = data.getPlayers().get(i);
            eq(p.getName(), row.getName(), ctx + ": fila nombre");
            eq(profs.get(i).getAvatarResourcePath(), row.getAvatarResourcePath(), ctx + ": fila avatar");
            check(row.getAvatarResourcePath() != null, ctx + ": ruta de avatar no nula");
            eqInt(model.getPlayerPoints(p), row.getRemainingPoints(), ctx + ": fila puntos restantes");
            eqInt(p.getTiles().size(), row.getRemainingTiles(), ctx + ": fila fichas restantes");
            check(row.isWinner() == winners.contains(p), ctx + ": fila bandera ganador");
            if (!model.isBlocked() && row.isWinner()) {
                eqInt(0, row.getRemainingTiles(), ctx + ": ganador por domino con 0 fichas en resultado");
                eqInt(0, row.getRemainingPoints(), ctx + ": ganador por domino con 0 puntos en resultado");
            }
            if (model.isBlocked() && row.isWinner()) {
                eqInt(minPips, row.getRemainingPoints(), ctx + ": ganador de tranca con minimo en resultado");
            }
        }
    }

    private static boolean allOthersZero(MatchModel model, Player winner) {
        for (Player p : model.getPlayers()) {
            if (p != winner && p.getRemainingPips() != 0) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Comer/pasar forzado, mensajes y validaciones de estado
    // ------------------------------------------------------------------
    private static void testForcedDrawPassAndMessages() throws Exception {
        List<PlayerProfile> profs = profiles(2);
        MatchModel model = new MatchModel(profs, 7);
        Player cur = model.getCurrentPlayer();
        Player other = other(model, cur);
        Board board = model.getBoard();
        board.clear();
        board.addTileBeginning(tile(901, 6, 6));
        setHand(cur, tile(902, 0, 0));
        setHand(other, tile(903, 1, 1));
        model.getPool().reset();
        model.getPool().addTile(tile(904, 2, 3));

        check(!model.hasPlayableTile(cur), "0|0 no es jugable con extremos 6");
        check(model.canDraw(), "canDraw true sin jugada y con pozo");
        check(!model.canPass(), "canPass false con pozo no vacio");

        // playSelected sin seleccion
        check(!model.playSelected(BoardSide.RIGHT), "playSelected sin seleccion devuelve false");
        check(model.getStatusMessage() != null && !model.getStatusMessage().isEmpty(),
                "Mensaje no vacio sin seleccion");

        // playSelected invalido conserva seleccion y estado
        Tile t = cur.getTiles().getFirst();
        model.selectTile(t);
        check(!model.playSelected(BoardSide.LEFT), "Jugar ficha incompatible devuelve false");
        check(model.getSelectedTile() == t, "Seleccion se conserva tras jugada invalida");
        check(!model.getStatusMessage().isEmpty(), "Mensaje de error de jugada invalida");
        eqInt(1, cur.getTiles().size(), "Mano intacta tras jugada invalida");
        eqInt(1, board.getTiles().size(), "Tablero intacto tras jugada invalida");
        eq(model.getCurrentPlayer(), cur, "Turno intacto tras jugada invalida");

        // Comer del pozo
        model.selectTile(null);
        eqInt(1, model.getPool().size(), "Pozo con 1 ficha antes de comer");
        Tile drawnBefore = model.getPool().getTiles().getFirst();
        boolean okDraw = model.draw();
        check(okDraw, "draw() devuelve true");
        check(model.getStatusMessage() != null && model.getStatusMessage().contains("Comiste"),
                "Mensaje de comer: " + model.getStatusMessage());
        eqInt(0, model.getPool().size(), "Pozo vacio tras comer");
        eqInt(2, cur.getTiles().size(), "Mano crece a 2 tras comer");
        check(cur.hasTile(drawnBefore), "Ficha comida esta en la mano");
        check(model.getCurrentPlayer() == cur, "Comer no cambia turno");
        check(!model.canDraw(), "Sin pozo no se puede comer");
        check(model.canPass(), "Sin jugada y pozo vacio se puede pasar");

        // Pasar turno
        String curName = cur.getName();
        boolean okPass = model.pass();
        check(okPass, "pass() devuelve true");
        check(model.getStatusMessage() != null && model.getStatusMessage().contains("pasó"),
                "Mensaje de pase: " + model.getStatusMessage());
        check(model.getCurrentPlayer() == other, "Turno pasa al otro jugador");
        check(model.getSelectedTile() == null, "Seleccion se limpia al pasar");

        // El otro jugador tampoco tiene jugada ni pozo -> pasa y termina en tranca
        check(model.canPass(), "El otro jugador tambien puede pasar");
        boolean okLast = model.pass();
        check(okLast, "Ultimo pase devuelve true");
        check(model.isFinished() && model.isBlocked(), "Dos pases consecutivos terminan por tranca");
        check(model.getStatusMessage().contains("Tranca"),
                "Mensaje final de tranca: " + model.getStatusMessage());
        check(model.getWinners().contains(other), "Gana el de menos puntos (1|1 = 2 vs 5)");
        eqInt(5, model.getWinnerPoints(), "Puntos de no ganadores (0+0 + 2+3 = 5)");
        eqInt(5, model.getPlayerPoints(cur), "Puntos restantes del perdedor");
        validateFinishedModel(model, profs, "tranca forzada MatchModel");
        check(model.getStatusMessage().contains(curName) || model.getStatusMessage().contains(other.getName()),
                "Mensaje de tranca incluye nombre de jugador");

        // No se puede comer si hay jugada
        MatchModel m2 = new MatchModel(profiles(2), 7);
        Player c2 = m2.getCurrentPlayer();
        int handBefore = c2.getTiles().size();
        int poolBefore = m2.getPool().size();
        check(!m2.canDraw(), "canDraw false si hay ficha jugable (tablero vacio)");
        check(!m2.draw(), "draw() false si hay ficha jugable");
        check(m2.getStatusMessage() != null && !m2.getStatusMessage().isEmpty(),
                "Mensaje de error al comer con jugada");
        eqInt(handBefore, c2.getTiles().size(), "Mano intacta tras draw invalido");
        eqInt(poolBefore, m2.getPool().size(), "Pozo intacto tras draw invalido");
        eq(m2.getCurrentPlayer(), c2, "Turno intacto tras draw invalido");

        // No se puede pasar si el pozo no esta vacio
        Player c2other = other(m2, c2);
        m2.getBoard().clear();
        m2.getBoard().addTileBeginning(tile(911, 6, 6));
        setHand(c2, tile(912, 0, 0), tile(915, 5, 5));
        setHand(c2other, tile(913, 1, 1));
        m2.getPool().reset();
        m2.getPool().addTile(tile(914, 2, 2));
        check(!m2.canPass(), "canPass false con pozo no vacio y sin jugada");
        check(!m2.pass(), "pass() false con pozo no vacio");
        check(m2.getStatusMessage() != null && !m2.getStatusMessage().isEmpty(),
                "Mensaje de error al pasar con pozo no vacio");
        check(m2.getCurrentPlayer() == c2, "Turno intacto tras pass invalido");
        eqInt(1, m2.getPool().size(), "Pozo intacto tras pass invalido");

        // Play valido cambia estado y mensaje
        m2.getBoard().clear();
        m2.getPool().reset();
        Tile jugable = c2.getTiles().getFirst();
        m2.selectTile(jugable);
        check(m2.playSelected(BoardSide.RIGHT), "Primera ficha en tablero vacio se juega");
        eqInt(1, m2.getBoard().getTiles().size(), "Tablero con 1 ficha");
        check(!c2.hasTile(jugable), "Ficha jugada sale de la mano");
        check(m2.getStatusMessage().contains("colocó"), "Mensaje de colocacion: " + m2.getStatusMessage());
        check(m2.getCurrentPlayer() == c2other, "Turno avanza al otro jugador");
    }

    private static void testInvalidConfigurations() throws Exception {
        expectThrows(IllegalArgumentException.class, () -> new MatchModel(null, 7),
                "MatchModel con perfiles null");
        expectThrows(IllegalArgumentException.class, () -> new MatchModel(profiles(1), 7),
                "MatchModel con 1 perfil");
        List<PlayerProfile> five = new ArrayList<>(profiles(4));
        five.add(new PlayerProfile("Extra", "El_sol"));
        expectThrows(IllegalArgumentException.class, () -> new MatchModel(five, 7),
                "MatchModel con 5 perfiles");
        List<PlayerProfile> withNull = new ArrayList<>();
        withNull.add(new PlayerProfile("Ana", "El_Gallo"));
        withNull.add(null);
        expectThrows(IllegalArgumentException.class, () -> new MatchModel(withNull, 7),
                "MatchModel con perfil null");
        expectThrows(IllegalStateException.class, () -> new MatchModel(profiles(2), 0),
                "MatchModel con 0 fichas por jugador (dominio rechaza)");
        expectThrows(IllegalStateException.class, () -> new MatchModel(profiles(2), 8),
                "MatchModel con 8 fichas por jugador (dominio rechaza)");
    }

    // ------------------------------------------------------------------
    // Lobby / AvatarSelection / LobbySetup
    // ------------------------------------------------------------------
    private static void testLobbyAndAvatarSelection() throws Exception {
        AvatarSelectionModel avatar = new AvatarSelectionModel();
        check(!avatar.hasSelection(), "AvatarSelectionModel inicia sin seleccion");
        check(avatar.getSelectedAvatarKey() == null, "Clave inicial null");
        List<String> available = avatar.getAvailableAvatars();
        eqInt(8, available.size(), "8 avatares disponibles");
        eqInt(8, new HashSet<>(available).size(), "Avatares disponibles sin duplicados");
        eq(available, LobbySetup.availableAvatars(), "AvatarSelectionModel usa LobbySetup.availableAvatars");

        check(avatar.selectAvatar("El_diablito"), "selectAvatar clave valida devuelve true");
        eq("El_diablito", avatar.getSelectedAvatarKey(), "Avatar seleccionado El_diablito");
        check(avatar.hasSelection(), "hasSelection true");
        check(!avatar.selectAvatar("NoExiste"), "selectAvatar clave invalida devuelve false");
        eq("El_diablito", avatar.getSelectedAvatarKey(), "Clave invalida no cambia la seleccion");
        check(!avatar.selectAvatar(null), "selectAvatar(null) devuelve false");
        eq("El_diablito", avatar.getSelectedAvatarKey(), "null no cambia la seleccion");

        avatar.syncFromKey("La_chalupa");
        eq("La_chalupa", avatar.getSelectedAvatarKey(), "syncFromKey clave valida");
        avatar.syncFromKey("desconocida");
        check(!avatar.hasSelection(), "syncFromKey desconocida limpia la seleccion");
        avatar.syncFromKey("El_sol");
        avatar.clearSelection();
        check(!avatar.hasSelection(), "clearSelection limpia la seleccion");

        // LobbyModel + AvatarSelectionModel + LobbySetup para 2, 3 y 4 jugadores
        check(avatar.selectAvatar("El_diablito"), "Seleccionar avatar para el lobby");
        for (int count = 2; count <= 4; count++) {
            LobbyModel lobby = new LobbyModel(count, avatar.getSelectedAvatarKey());
            eqInt(count, lobby.getPlayerCount(), "LobbyModel playerCount " + count);
            eq("El_diablito", lobby.getFirstAvatarKey(), "LobbyModel usa avatar seleccionado");
            eqInt(7, lobby.getTilesPerPlayer(), "LobbyModel 7 fichas por jugador");
            List<PlayerProfile> profs = lobby.buildProfiles();
            eqInt(count, profs.size(), "buildProfiles cantidad " + count);
            Set<String> keys = new HashSet<>();
            Set<String> names = new HashSet<>();
            for (PlayerProfile p : profs) {
                check(p != null, "Perfil no nulo");
                check(p.getName() != null && !p.getName().isEmpty(), "Nombre de perfil no vacio");
                check(p.getAvatarKey() != null && available.contains(p.getAvatarKey()),
                        "Avatar de perfil valido: " + p.getAvatarKey());
                keys.add(p.getAvatarKey());
                names.add(p.getName());
                String path = ImagesSourcers.getAvatarResourcePath(p.getAvatarKey());
                check(path != null && path.startsWith("/avatars/"), "Ruta de avatar de perfil");
                check(ImagesSourcers.loadImage(p.getAvatarResourcePath()) != null,
                        "Avatar del perfil carga desde classpath: " + p.getAvatarResourcePath());
            }
            eqInt(count, keys.size(), "Avatares distintos para " + count + " perfiles");
            eqInt(count, names.size(), "Nombres distintos para " + count + " perfiles");
            eq("El_diablito", profs.get(0).getAvatarKey(), "Jugador 1 usa el avatar elegido");
            String desc = lobby.describePlayers();
            check(desc != null && !desc.isEmpty(), "describePlayers no vacio");
            check(desc.contains(profs.get(0).getName()), "describePlayers incluye al jugador 1");
        }

        // LobbyModel por defecto, normalizacion y validaciones
        LobbyModel defaults = new LobbyModel();
        eqInt(4, defaults.getPlayerCount(), "LobbyModel por defecto 4 jugadores");
        eq(LobbySetup.availableAvatars().get(0), defaults.getFirstAvatarKey(),
                "Avatar por defecto es el primero disponible");
        defaults.setPlayerCount(3);
        eqInt(3, defaults.getPlayerCount(), "setPlayerCount(3)");
        defaults.setFirstAvatarKey("NoExiste");
        eq(LobbySetup.availableAvatars().get(0), defaults.getFirstAvatarKey(),
                "setFirstAvatarKey desconocida normaliza al primero");
        eqInt(7, defaults.getTilesPerPlayer(), "Tiles por defecto 7");
        expectThrows(IllegalArgumentException.class, () -> defaults.setPlayerCount(1),
                "LobbyModel rechaza 1 jugador");
        expectThrows(IllegalArgumentException.class, () -> defaults.setPlayerCount(5),
                "LobbyModel rechaza 5 jugadores");
        expectThrows(IllegalArgumentException.class, () -> new LobbyModel(1, "El_Gallo"),
                "Constructor LobbyModel rechaza 1 jugador");
        expectThrows(IllegalArgumentException.class, () -> new LobbyModel(5, "El_Gallo"),
                "Constructor LobbyModel rechaza 5 jugadores");

        // LobbySetup directo
        eq(LobbySetup.availableAvatars().get(0), LobbySetup.normalizeAvatarKey(null),
                "normalizeAvatarKey(null) -> primer avatar");
        eq(LobbySetup.availableAvatars().get(0), LobbySetup.normalizeAvatarKey("NoExiste"),
                "normalizeAvatarKey(desconocida) -> primer avatar");
        eq("La_dama", LobbySetup.normalizeAvatarKey("La_dama"), "normalizeAvatarKey valida");
        expectThrows(IllegalArgumentException.class, () -> LobbySetup.buildProfiles("El_Gallo", 1),
                "LobbySetup.buildProfiles rechaza 1 jugador");
        expectThrows(IllegalArgumentException.class, () -> LobbySetup.buildProfiles("El_Gallo", 5),
                "LobbySetup.buildProfiles rechaza 5 jugadores");
        for (int count = 2; count <= 4; count++) {
            List<PlayerProfile> profs = LobbySetup.buildProfiles("El_Valiente", count);
            eqInt(count, profs.size(), "LobbySetup.buildProfiles tamano " + count);
            Set<String> keys = new HashSet<>();
            for (PlayerProfile p : profs) {
                keys.add(p.getAvatarKey());
            }
            eqInt(count, keys.size(), "LobbySetup avatares distintos " + count);
            eq("El_Valiente", profs.get(0).getAvatarKey(), "LobbySetup respeta el avatar del jugador 1");
        }

        // Integracion con GameSession y MatchModel
        GameSession session = GameSession.getInstance();
        session.reset();
        try {
            check(avatar.selectAvatar("El_sol"), "Seleccionar avatar para integracion");
            LobbyModel lobby = new LobbyModel(3, avatar.getSelectedAvatarKey());
            List<PlayerProfile> profs = lobby.buildProfiles();
            session.setSelectedAvatarKey(avatar.getSelectedAvatarKey());
            session.setProfiles(profs);
            session.setTilesPerPlayer(lobby.getTilesPerPlayer());
            eqInt(3, session.getPlayerCount(), "GameSession con 3 perfiles del lobby");
            eq("El_sol", session.getSelectedAvatarKey(), "GameSession con avatar elegido");
            eqInt(7, session.getTilesPerPlayer(), "GameSession con 7 fichas");
            eq(profs, session.getProfiles(), "GameSession conserva los perfiles del lobby");

            MatchModel model = new MatchModel(session.getProfiles(), session.getTilesPerPlayer());
            checkInitialModel(model, profs, 3, 7);
        } finally {
            session.reset();
        }
    }
}
