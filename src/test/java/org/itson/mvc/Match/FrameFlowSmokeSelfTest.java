package org.itson.mvc.Match;

import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import org.itson.domaincomponent.domain.Player;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;
import org.itson.game.GameSession;
import org.itson.game.PlayerProfile;
import org.itson.mvc.player.PlayerInfoComponent;
import org.itson.screens.frmMatch;

/**
 * Smoke test del flujo de frames reales (frmMatch + MatchController).
 * En modo headless se salta con [SKIP] headless y codigo 0. No usa
 * EXIT_ON_CLOSE para que la JVM del test termine; oculta y hace dispose().
 */
public class FrameFlowSmokeSelfTest {

    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("[SKIP] headless");
            return;
        }
        AtomicReference<Throwable> error = new AtomicReference<>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    runFlow();
                } catch (Throwable t) {
                    error.set(t);
                }
            });
        } catch (Throwable t) {
            error.set(t);
        }
        if (error.get() != null) {
            System.err.println("[FALLO] FrameFlowSmokeSelfTest: " + error.get().getMessage());
            error.get().printStackTrace(System.err);
            System.exit(1);
        }
        System.out.println("OK: 1 pruebas");
        System.exit(0);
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

    private static int indexOf(Player[] players, Player target) {
        for (int i = 0; i < players.length; i++) {
            if (players[i] == target) {
                return i;
            }
        }
        return -1;
    }

    private static void runFlow() throws Exception {
        GameSession session = GameSession.getInstance();
        session.reset();
        List<PlayerProfile> profiles = new ArrayList<>();
        profiles.add(new PlayerProfile("Ana", "El_Gallo"));
        profiles.add(new PlayerProfile("Luis", "La_dama"));
        session.setProfiles(profiles);
        session.setTilesPerPlayer(7);

        frmMatch frame = frmMatch.getInstance();
        frame.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        try {
            frame.startNewMatch();

            check(frame.getMatchController() != null, "getMatchController no nulo");
            MatchModel model = frame.getMatchModel();
            check(model != null, "getMatchModel no nulo tras startNewMatch");
            check(model.getMatch() != null, "Match de dominio creado");
            Player[] players = model.getPlayers();
            check(players != null && players.length == 2, "Hay 2 jugadores");
            for (Player p : players) {
                check(p != null, "Jugador no nulo");
                eqInt(7, p.getTiles().size(), "Jugador con 7 fichas");
            }
            eqInt(14, model.getPool().size(), "Pozo con 14 fichas");
            check(model.getBoard().isEmpty(), "Tablero vacio al iniciar");
            check(!model.isFinished(), "Partida no terminada al iniciar");
            check(model.getCurrentPlayer() != null, "Hay jugador en turno");

            List<PlayerInfoComponent> infos = frame.getPlayerInfoComponents();
            check(infos != null && infos.size() == 2, "2 tarjetas de jugador en la vista");
            int curIndex = indexOf(players, model.getCurrentPlayer());
            check(curIndex >= 0, "Jugador actual localizado en players");
            check(infos.get(curIndex).getPlayerInfoModel().isActiveTurn(), "Tarjeta del jugador actual marcada en turno");
            eqInt(7, infos.get(curIndex).getPlayerInfoModel().getTileCount(), "Tarjeta muestra 7 fichas");

            check(frame.getBoardComponent().getBoardModel().getBoard() == model.getBoard(),
                    "BoardComponent apunta al tablero del modelo");
            eqInt(14, frame.getPoolComponent().getPoolModel().getRemainingCount(),
                    "PoolComponent muestra 14 fichas");
            eqInt(7, frame.getHandComponent().getHandModel().getTiles().size(),
                    "HandComponent muestra 7 fichas del jugador actual");
            eqInt(7, frame.getHandComponent().getHandView().getTileComponents().size(),
                    "HandView construye 7 TileComponent");

            // Simular jugada con el controller usando una ficha jugable del jugador actual
            Player current = model.getCurrentPlayer();
            Tile tile = null;
            for (Tile t : current.getTiles()) {
                if (model.getBoard().isEmpty() || model.getBoard().canPlace(t)) {
                    tile = t;
                    break;
                }
            }
            check(tile != null, "Hay una ficha jugable en la mano del jugador actual");
            frame.getMatchController().onTileSelected(tile);
            check(model.getSelectedTile() == tile, "onTileSelected actualiza la seleccion del modelo");
            check(frame.getBoardComponent().getBoardModel().getSelectedTile() == tile,
                    "BoardComponent refleja la ficha seleccionada");

            BoardSide side = BoardSide.RIGHT; // tablero vacio acepta cualquier extremo
            frame.getMatchController().onBoardSideClicked(side);

            eqInt(1, model.getBoard().getTiles().size(), "La ficha se coloco en el tablero");
            check(!current.hasTile(tile), "La ficha jugada salio de la mano");
            eqInt(6, current.getTiles().size(), "La mano del jugador paso de 7 a 6 fichas");
            check(model.getSelectedTile() == null, "Seleccion limpia tras jugar");
            check(frame.getBoardComponent().getBoardModel().getSelectedTile() == null,
                    "BoardComponent sin seleccion tras jugar");
            check(model.getStatusMessage() != null && model.getStatusMessage().contains("colocó"),
                    "Mensaje de estado tras jugar: " + model.getStatusMessage());
            check(!model.isFinished(), "No termina con la primera ficha");
            Player next = model.getCurrentPlayer();
            check(next != null && next != current, "El turno pasa al otro jugador");
            eqInt(7, frame.getHandComponent().getHandModel().getTiles().size(),
                    "La mano mostrada corresponde al nuevo jugador en turno (7 fichas)");
            check(next.getName().equals(frame.getHandComponent().getHandModel().getPlayerName()),
                    "HandComponent muestra el nombre del nuevo jugador en turno");
            int nextIndex = indexOf(players, next);
            check(infos.get(nextIndex).getPlayerInfoModel().isActiveTurn(),
                    "Tarjeta del nuevo jugador marcada en turno");
            check(!infos.get(curIndex).getPlayerInfoModel().isActiveTurn(),
                    "Tarjeta del jugador anterior ya no esta en turno");
            eqInt(14, frame.getPoolComponent().getPoolModel().getRemainingCount(),
                    "El pozo sigue con 14 fichas tras jugar (no se comio)");

            // Revancha desde la vista: startNewMatch deja una partida nueva y limpia
            MatchModel firstModel = model;
            frame.startNewMatch();
            MatchModel rematch = frame.getMatchModel();
            check(rematch != null && rematch != firstModel, "startNewMatch crea un MatchModel nuevo");
            eqInt(2, rematch.getPlayers().length, "Revancha con 2 jugadores");
            for (Player p : rematch.getPlayers()) {
                eqInt(7, p.getTiles().size(), "Revancha reparte 7 fichas");
            }
            eqInt(14, rematch.getPool().size(), "Revancha con pozo de 14");
            check(rematch.getBoard().isEmpty(), "Revancha con tablero vacio");
            check(frame.getPlayerInfoComponents().size() == 2, "Revancha mantiene 2 tarjetas");
            eqInt(7, frame.getHandComponent().getHandView().getTileComponents().size(),
                    "Revancha reconstruye la mano con 7 fichas");
            eqInt(14, frame.getPoolComponent().getPoolModel().getRemainingCount(),
                    "Revancha actualiza el pozo en la vista");
        } finally {
            frame.setVisible(false);
            frame.dispose();
            session.reset();
        }
    }
}
