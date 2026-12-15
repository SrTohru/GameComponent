package org.itson.mvc.Match;

import java.util.ArrayList;
import java.util.List;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.Match;
import org.itson.domaincomponent.domain.Player;
import org.itson.domaincomponent.domain.Pool;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;
import org.itson.enums.ImagesSourcers;
import org.itson.game.PlayerProfile;

/**
 * Autoprueba headless de MatchModel (sin JUnit ni Swing): reparto,
 * validaciones, acciones inválidas, partidas completas de 2, 3 y 4 jugadores
 * y revancha.
 */
public class MatchModelSelfTest {

    private static final int MAX_ITERATIONS = 2000;
    private static final int GAMES_PER_COUNT = 10;

    private static int tests = 0;

    public static void main(String[] args) {
        System.setProperty("java.awt.headless", "true");
        try {
            testConstructionAndDeal();
            testInvalidActions();
            testTurnAndMessages();
            for (int players = 2; players <= 4; players++) {
                testFullMatches(players, GAMES_PER_COUNT);
            }
            testRematchReuse();
        } catch (Throwable t) {
            System.out.println("FALLO: " + t.getMessage());
            t.printStackTrace(System.out);
            System.exit(1);
        }
        System.out.println("OK: " + tests + " pruebas");
    }

    private static void check(boolean condition, String message) {
        tests++;
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static List<PlayerProfile> makeProfiles(int count) {
        String[] keys = ImagesSourcers.getAvatarKeys();
        List<PlayerProfile> profiles = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            profiles.add(new PlayerProfile(keys[i % keys.length]));
        }
        return profiles;
    }

    private static int totalTiles(MatchModel model) {
        int total = model.getBoard().getTiles().size() + model.getPool().size();
        for (Player p : model.getPlayers()) {
            total += p.getTiles().size();
        }
        return total;
    }

    private static void expectIllegalArgument(Runnable action, String message) {
        boolean thrown = false;
        try {
            action.run();
        } catch (IllegalArgumentException ex) {
            thrown = true;
        }
        check(thrown, message);
    }

    private static void testConstructionAndDeal() {
        expectIllegalArgument(() -> new MatchModel(null, 7), "perfiles nulos debe rechazarse");
        expectIllegalArgument(() -> new MatchModel(makeProfiles(1), 7), "1 jugador debe rechazarse");
        expectIllegalArgument(() -> new MatchModel(makeProfiles(5), 7), "5 jugadores debe rechazarse");

        boolean badTilesThrown = false;
        try {
            new MatchModel(makeProfiles(2), 15);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            badTilesThrown = true;
        }
        check(badTilesThrown, "fichas por jugador fuera de rango debe rechazarse");

        for (int count = 2; count <= 4; count++) {
            List<PlayerProfile> profiles = makeProfiles(count);
            MatchModel model = new MatchModel(profiles, 7);
            Player[] players = model.getPlayers();
            check(players.length == count, "se crean " + count + " jugadores");
            check(model.getProfiles().equals(profiles), "getProfiles conserva los perfiles");
            check(model.getMatch() != null, "getMatch no es nulo");
            check(model.getMatch().getBoard() == Board.getInstance(), "el tablero es el singleton");
            check(model.getMatch().getPool() == Pool.getInstance(), "el pozo es el singleton");
            check(model.getBoard() == Board.getInstance(), "getBoard devuelve el tablero");
            check(model.getPool() == model.getMatch().getPool(), "getPool devuelve el pozo");
            check(model.getBoard().isEmpty(), "el tablero inicia vacío");
            check(model.getPool().size() == 28 - 7 * count, "el pozo inicia con " + (28 - 7 * count) + " fichas");
            check(!model.isFinished(), "la partida inicia activa");
            check(model.getMatch().isInGame(), "el dominio marca partida en curso");
            check(model.getSelectedTile() == null, "no hay ficha seleccionada al inicio");
            check(model.getStatusMessage().isEmpty(), "el mensaje de estado inicia vacío");
            Player current = model.getCurrentPlayer();
            check(model.getMatch().getCurrentPlayer() == current, "getCurrentPlayer delega en el dominio");
            check(current != null, "hay jugador inicial");
            int turnCount = 0;
            for (int i = 0; i < players.length; i++) {
                Player p = players[i];
                check(p.getName().equals(profiles.get(i).getName()), "nombre del jugador " + i);
                check(model.getProfile(p) == profiles.get(i), "perfil asociado al jugador " + i);
                check(p.getTiles().size() == 7, "el jugador " + i + " recibe 7 fichas");
                if (p.isTurn()) {
                    turnCount++;
                }
            }
            check(turnCount == 1 && current.isTurn(), "solo el jugador inicial tiene el turno");
            check(totalTiles(model) == 28, "hay 28 fichas entre tablero, pozo y manos");
        }
        MatchModel fiveTiles = new MatchModel(makeProfiles(2), 5);
        check(fiveTiles.getPool().size() == 18, "con 5 fichas por jugador el pozo queda con 18");
        check(fiveTiles.getPlayers()[0].getTiles().size() == 5, "se reparten 5 fichas por jugador");
    }

    private static void testInvalidActions() {
        List<PlayerProfile> profiles = makeProfiles(2);
        MatchModel model = new MatchModel(profiles, 7);
        Player current = model.getCurrentPlayer();
        Player other = model.getPlayers()[0] == current ? model.getPlayers()[1] : model.getPlayers()[0];

        // Selección nula.
        model.selectTile(null);
        check(!model.playSelected(BoardSide.LEFT), "playSelected sin selección devuelve false");
        check("Selecciona una ficha primero.".equals(model.getStatusMessage()),
                "mensaje al jugar sin selección: " + model.getStatusMessage());
        check(model.getSelectedTile() == null, "sin selección tras intento fallido");

        // Tablero vacío: el actual siempre tiene jugada, no puede comer ni pasar.
        check(!model.canDraw(), "con tablero vacío no se puede comer");
        check(!model.canPass(), "con tablero vacío no se puede pasar");
        check(!model.draw(), "draw sin poder comer devuelve false");
        check(!model.getStatusMessage().isEmpty(), "draw inválido deja mensaje del dominio");
        check(!model.pass(), "pass sin poder pasar devuelve false");
        check(!model.getStatusMessage().isEmpty(), "pass inválido deja mensaje del dominio");
        check(current.getTiles().size() == 7, "la mano no cambia con acciones inválidas");
        check(model.getPool().size() == 14, "el pozo no cambia con acciones inválidas");
        check(model.getCurrentPlayer() == current, "el turno no cambia con acciones inválidas");

        // Ficha que no pertenece al jugador actual.
        Tile foreign = other.getTiles().get(0);
        model.selectTile(foreign);
        check(model.getSelectedTile() == foreign, "la ficha ajena queda seleccionada");
        check(!model.playSelected(BoardSide.RIGHT), "jugar ficha ajena devuelve false");
        check(!model.getStatusMessage().isEmpty(), "jugar ficha ajena deja mensaje del dominio");
        check(model.getSelectedTile() == foreign, "la selección se conserva tras error");
        check(model.getBoard().isEmpty(), "el tablero sigue vacío tras error");
        check(current.getTiles().size() == 7, "la mano sigue intacta tras error");
        check(current == model.getCurrentPlayer(), "el turno no cambia tras error");

        // Primera jugada válida.
        Tile first = current.getTiles().get(0);
        model.selectTile(first);
        check(model.playSelected(BoardSide.LEFT), "la primera ficha se coloca en tablero vacío");
        check(model.getSelectedTile() == null, "la selección se limpia tras jugar");
        check(model.getBoard().getTiles().size() == 1, "el tablero tiene una ficha");
        check(current.getTiles().size() == 6, "la mano del jugador inicial baja a 6");
        check(model.getCurrentPlayer() != current, "el turno avanza");

        // Jugada en un extremo inválido (si existe una ficha no colocable en algún lado).
        Player now = model.getCurrentPlayer();
        Board board = model.getBoard();
        Tile badTile = null;
        BoardSide badSide = null;
        for (Tile t : now.getTiles()) {
            if (!board.canPlaceLeft(t)) {
                badTile = t;
                badSide = BoardSide.LEFT;
                break;
            }
            if (!board.canPlaceRight(t)) {
                badTile = t;
                badSide = BoardSide.RIGHT;
                break;
            }
        }
        if (badTile != null) {
            model.selectTile(badTile);
            int handBefore = now.getTiles().size();
            check(!model.playSelected(badSide), "colocar en extremo inválido devuelve false");
            check(!model.getStatusMessage().isEmpty(), "jugada inválida deja mensaje del dominio");
            check(model.getSelectedTile() == badTile, "la selección se conserva tras jugada inválida");
            check(now.getTiles().size() == handBefore, "la mano no cambia tras jugada inválida");
            check(model.getCurrentPlayer() == now, "el turno no cambia tras jugada inválida");
        }
    }

    private static void testTurnAndMessages() {
        MatchModel model = new MatchModel(makeProfiles(2), 7);
        Player current = model.getCurrentPlayer();
        Tile tile = current.getTiles().get(0);
        String tileText = tile.toString();
        model.selectTile(tile);
        check(model.playSelected(BoardSide.RIGHT), "jugada inicial válida");
        check(model.getStatusMessage().equals(current.getName() + " colocó " + tileText),
                "mensaje de jugada: " + model.getStatusMessage());
        // Comer no cambia el turno y deja mensaje "Comiste ...".
        Player now = model.getCurrentPlayer();
        while (!model.isFinished() && model.canDraw()) {
            int poolBefore = model.getPool().size();
            int handBefore = now.getTiles().size();
            check(model.draw(), "comer mientras canDraw");
            check(model.getStatusMessage().startsWith("Comiste "), "mensaje al comer: " + model.getStatusMessage());
            check(model.getPool().size() == poolBefore - 1, "el pozo baja al comer");
            check(now.getTiles().size() == handBefore + 1, "la mano sube al comer");
            check(model.getCurrentPlayer() == now, "comer no cambia el turno");
        }
        // setStatusMessage normaliza null a cadena vacía.
        model.setStatusMessage(null);
        check("".equals(model.getStatusMessage()), "setStatusMessage(null) deja mensaje vacío");
    }

    private static void testFullMatches(int playerCount, int games) {
        for (int g = 0; g < games; g++) {
            List<PlayerProfile> profiles = makeProfiles(playerCount);
            MatchModel model = new MatchModel(profiles, 7);
            check(model.getPool().size() == 28 - 7 * playerCount,
                    "pozo inicial con " + playerCount + " jugadores");
            int iterations = 0;
            while (!model.isFinished() && iterations < MAX_ITERATIONS) {
                iterations++;
                Player current = model.getCurrentPlayer();
                check(current != null, "hay jugador en turno mientras la partida sigue");
                check(totalTiles(model) == 28, "siempre hay 28 fichas en juego");
                Board board = model.getBoard();

                Tile playable = null;
                for (Tile t : current.getTiles()) {
                    if (board.canPlace(t)) {
                        playable = t;
                        break;
                    }
                }
                boolean hasPlayable = playable != null;
                check(model.hasPlayableTile(current) == hasPlayable, "hasPlayableTile coherente con el tablero");

                if (hasPlayable) {
                    check(!model.canDraw(), "con ficha jugable no se puede comer");
                    check(!model.canPass(), "con ficha jugable no se puede pasar");
                    BoardSide side;
                    if (board.isEmpty()) {
                        side = BoardSide.RIGHT;
                    } else if (board.canPlaceRight(playable)) {
                        side = BoardSide.RIGHT;
                    } else {
                        side = BoardSide.LEFT;
                    }
                    int handBefore = current.getTiles().size();
                    int boardBefore = board.getTiles().size();
                    String tileText = playable.toString();
                    model.selectTile(playable);
                    check(model.getSelectedTile() == playable, "la ficha se registra como seleccionada");
                    boolean ok = model.playSelected(side);
                    check(ok, "playSelected acepta jugada válida: " + model.getStatusMessage());
                    check(model.getSelectedTile() == null, "la selección se limpia tras jugar");
                    check(current.getTiles().size() == handBefore - 1, "la mano baja al colocar ficha");
                    check(board.getTiles().size() == boardBefore + 1, "el tablero crece al colocar ficha");
                    if (model.isFinished()) {
                        check(!model.isBlocked(), "el dominó no es tranca");
                        check(model.getMatch().getWinner() == current, "gana quien se quedó sin fichas");
                        check(current.getTiles().isEmpty(), "el ganador por dominó queda sin fichas");
                        check(model.getStatusMessage().startsWith("¡Dominó!"),
                                "mensaje de dominó: " + model.getStatusMessage());
                    } else {
                        check(model.getCurrentPlayer() != current, "el turno avanza tras jugar");
                        check(model.getStatusMessage().equals(current.getName() + " colocó " + tileText),
                                "mensaje de jugada: " + model.getStatusMessage());
                    }
                } else if (model.canDraw()) {
                    check(!model.canPass(), "con pozo disponible no se puede pasar");
                    int handBefore = current.getTiles().size();
                    int poolBefore = model.getPool().size();
                    boolean ok = model.draw();
                    check(ok, "draw funciona cuando canDraw: " + model.getStatusMessage());
                    check(model.getStatusMessage().startsWith("Comiste "),
                            "mensaje de comer: " + model.getStatusMessage());
                    check(current.getTiles().size() == handBefore + 1, "la mano crece al comer");
                    check(model.getPool().size() == poolBefore - 1, "el pozo decrece al comer");
                    check(model.getCurrentPlayer() == current, "comer no cambia el turno");
                } else {
                    check(model.canPass(), "sin jugada y sin pozo se debe poder pasar");
                    boolean ok = model.pass();
                    check(ok, "pass funciona cuando canPass: " + model.getStatusMessage());
                    check(model.getSelectedTile() == null, "la selección se limpia tras pasar");
                    if (model.isFinished()) {
                        check(model.isBlocked(), "el fin tras pasar es tranca");
                        check(model.getStatusMessage().startsWith("Tranca:"),
                                "mensaje de tranca: " + model.getStatusMessage());
                    } else {
                        check(model.getCurrentPlayer() != current, "el turno avanza tras pasar");
                        check(model.getStatusMessage().equals(current.getName() + " pasó turno"),
                                "mensaje de pasar: " + model.getStatusMessage());
                    }
                }
            }

            check(model.isFinished(), "la partida de " + playerCount + " jugadores termina (iteraciones: " + iterations + ")");
            check(iterations < MAX_ITERATIONS, "la partida termina dentro del límite de iteraciones");
            check(totalTiles(model) == 28, "al final siguen existiendo 28 fichas");
            check(!model.getMatch().isInGame(), "el dominio marca la partida como no activa");
            check(model.getCurrentPlayer() == null, "sin jugador en turno al terminar");
            check(model.getMatch().getCurrentPlayer() == null, "dominio sin jugador en turno al terminar");
            check(!model.canDraw() && !model.canPass(), "sin acciones disponibles al terminar");

            Match match = model.getMatch();
            List<Player> winners = model.getWinners();
            check(winners.equals(match.getWinners()), "getWinners coincide con el dominio");
            check(!winners.isEmpty(), "hay al menos un ganador");
            check(match.getWinner() != null, "getWinner no es nulo al terminar");

            int expectedWinnerPoints = 0;
            int minPips = Integer.MAX_VALUE;
            for (Player p : model.getPlayers()) {
                int points = model.getPlayerPoints(p);
                check(points == p.getRemainingPips(), "getPlayerPoints = pips restantes de " + p.getName());
                minPips = Math.min(minPips, points);
                if (!winners.contains(p)) {
                    expectedWinnerPoints += points;
                }
            }
            check(model.getWinnerPoints() == expectedWinnerPoints,
                    "getWinnerPoints = suma de puntos de los no ganadores");

            if (model.isBlocked()) {
                for (Player p : winners) {
                    check(p.getRemainingPips() == minPips, "ganador de tranca con el mínimo de puntos");
                }
                for (Player p : model.getPlayers()) {
                    check(p.getRemainingPips() >= minPips, "nadie tiene menos puntos que los ganadores");
                }
                check(model.getStatusMessage().startsWith("Tranca:"), "mensaje final de tranca");
            } else {
                check(winners.size() == 1, "en dominó hay un único ganador");
                Player winner = winners.get(0);
                check(match.getWinner() == winner, "getWinner coincide con el ganador");
                check(winner.getTiles().isEmpty(), "el ganador no tiene fichas");
                check(winner.getRemainingPips() == 0, "el ganador tiene 0 puntos restantes");
                for (Player p : model.getPlayers()) {
                    if (p != winner) {
                        check(!p.getTiles().isEmpty(), "los demás conservan fichas");
                    }
                }
                check(model.getStatusMessage().startsWith("¡Dominó!"), "mensaje final de dominó");
            }

            // Acciones después de terminar.
            Player winner = winners.get(0);
            model.selectTile(winner.getTiles().isEmpty() ? null : winner.getTiles().get(0));
            check(!model.playSelected(BoardSide.LEFT), "no se puede jugar con la partida terminada");
            check(!model.getStatusMessage().isEmpty(), "mensaje tras intentar jugar terminada");
            check(!model.draw(), "no se puede comer con la partida terminada");
            check(!model.pass(), "no se puede pasar con la partida terminada");

            // Revancha con los mismos perfiles.
            MatchModel rematch = new MatchModel(profiles, 7);
            check(!rematch.isFinished(), "la revancha inicia activa");
            check(rematch.getBoard().isEmpty(), "la revancha inicia con tablero vacío");
            check(rematch.getPool().size() == 28 - 7 * playerCount, "la revancha reparte el pozo correcto");
            for (Player p : rematch.getPlayers()) {
                check(p.getTiles().size() == 7, "la revancha reparte 7 fichas a cada jugador");
            }
        }
    }

    private static void testRematchReuse() {
        // Simula varias veces el flujo de MatchController.startNewMatch() con los mismos perfiles.
        List<PlayerProfile> profiles = makeProfiles(3);
        MatchModel previous = null;
        for (int round = 0; round < 3; round++) {
            MatchModel model = new MatchModel(profiles, 7);
            check(model.getPlayers().length == 3, "ronda " + round + " con 3 jugadores");
            check(model.getPool().size() == 7, "ronda " + round + " con pozo de 7");
            check(!model.isFinished(), "ronda " + round + " activa");
            if (previous != null) {
                check(model.getPlayers() != previous.getPlayers(), "cada partida crea sus propios jugadores");
            }
            previous = model;
        }
    }
}
