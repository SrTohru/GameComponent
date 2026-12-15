package org.itson.mvc.Match;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.itson.domaincomponent.domain.Match;
import org.itson.domaincomponent.domain.Player;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;
import org.itson.game.GameSession;
import org.itson.game.PlayerProfile;
import org.itson.mvc.Pool.PoolComponent;
import org.itson.mvc.board.BoardComponent;
import org.itson.mvc.player.HandComponent;
import org.itson.mvc.player.PlayerInfoComponent;
import org.itson.screens.frmLobby;
import org.itson.screens.frmMatch;
import org.itson.screens.frmResults;

/**
 * Controlador del flujo de partida: escucha los eventos de frmMatch, actualiza
 * MatchModel, sincroniza los componentes MVC (tablero, pozo, mano y tarjetas
 * de jugadores), la etiqueta de estado y los botones, y muestra frmResults
 * cuando la partida termina.
 */
public class MatchController {

    private final frmMatch view;
    private MatchModel model;
    private frmResults activeResultsDialog;
    private boolean resultsShownForCurrentMatch;
    private int lastShownIndex = -1;

    public MatchController(frmMatch vista) {
        if (vista == null) {
            throw new IllegalArgumentException("La vista de partida es obligatoria.");
        }
        this.view = vista;
    }

    public MatchModel getModel() {
        return model;
    }

    /**
     * Lee la configuración de GameSession, crea un MatchModel nuevo y
     * reconfigura la vista y sus componentes para la nueva partida.
     */
    public void startNewMatch() {
        if (activeResultsDialog != null && activeResultsDialog.isDisplayable()) {
            activeResultsDialog.dispose();
        }
        activeResultsDialog = null;
        resultsShownForCurrentMatch = false;
        lastShownIndex = -1;

        GameSession session = GameSession.getInstance();
        List<PlayerProfile> profiles = new ArrayList<>();
        if (session.getProfiles() != null) {
            for (PlayerProfile profile : session.getProfiles()) {
                if (profile != null) {
                    profiles.add(profile);
                }
            }
        }
        if (profiles.size() < 2) {
            profiles.clear();
            profiles.add(new PlayerProfile("El_Gallo"));
            profiles.add(new PlayerProfile("La_dama"));
        } else if (profiles.size() > 4) {
            profiles = new ArrayList<>(profiles.subList(0, 4));
        }

        int tilesPerPlayer = session.getTilesPerPlayer();
        if (tilesPerPlayer < 1 || tilesPerPlayer > 7) {
            tilesPerPlayer = 7;
        }
        while (profiles.size() * tilesPerPlayer > 28 && tilesPerPlayer > 1) {
            tilesPerPlayer--;
        }

        model = new MatchModel(profiles, tilesPerPlayer);
        model.setStatusMessage("");

        List<PlayerInfoComponent> components = new ArrayList<>();
        for (PlayerProfile profile : profiles) {
            components.add(new PlayerInfoComponent(profile));
        }
        view.setPlayerInfoComponents(components);
        refreshView();
        view.refreshView();
    }

    // ------------------------------------------------------------------
    // Eventos de la vista
    // ------------------------------------------------------------------

    public void onTileSelected(Tile tile) {
        if (model == null || model.isFinished() || tile == null) {
            return;
        }
        model.selectTile(tile);
        model.setStatusMessage("");
        view.getBoardComponent().setSelectedTile(tile);
        refreshView();
    }

    public void onBoardSideClicked(BoardSide side) {
        if (model == null) {
            return;
        }
        boolean played = model.playSelected(side);
        if (played) {
            view.getBoardComponent().setSelectedTile(null);
        }
        refreshView();
        if (model.isFinished()) {
            showResultsIfNeeded();
        }
    }

    public void onDrawRequested() {
        if (model == null) {
            return;
        }
        model.draw();
        refreshView();
    }

    public void onPassRequested() {
        if (model == null) {
            return;
        }
        model.pass();
        refreshView();
        if (model.isFinished()) {
            showResultsIfNeeded();
        }
    }

    public void onPauseRequested() {
        if (view.confirmPause()) {
            view.hideWindow();
            frmLobby.getInstance().setVisible(true);
        }
    }

    public void onRematchRequested() {
        if (activeResultsDialog != null && activeResultsDialog.isDisplayable()) {
            activeResultsDialog.dispose();
        }
        activeResultsDialog = null;
        startNewMatch();
    }

    public void onExitRequested() {
        if (activeResultsDialog != null && activeResultsDialog.isDisplayable()) {
            activeResultsDialog.dispose();
        }
        activeResultsDialog = null;
        view.hideWindow();
        frmLobby.getInstance().setVisible(true);
    }

    // ------------------------------------------------------------------
    // Sincronización modelo -> vista/componentes
    // ------------------------------------------------------------------

    /**
     * Sincroniza todos los componentes MVC, botones y la etiqueta de estado
     * con el estado actual de MatchModel.
     */
    public void refreshView() {
        if (model == null) {
            return;
        }
        Player current = model.getCurrentPlayer();
        boolean finished = model.isFinished();
        Tile selected = model.getSelectedTile();

        BoardComponent board = view.getBoardComponent();
        board.setBoard(model.getBoard());
        board.setSelectedTile(finished ? null : selected);
        board.setInputEnabled(!finished);
        board.refresh();

        PoolComponent pool = view.getPoolComponent();
        pool.setRemainingCount(model.getPool().size());
        pool.setDrawEnabled(!finished && model.canDraw());
        pool.refresh();

        HandComponent hand = view.getHandComponent();
        List<PlayerInfoComponent> playerComponents = view.getPlayerInfoComponents();
        Player[] players = model.getPlayers();
        List<Player> winners = finished ? model.getWinners() : Collections.emptyList();
        for (int i = 0; i < players.length && i < playerComponents.size(); i++) {
            PlayerInfoComponent panel = playerComponents.get(i);
            Player player = players[i];
            panel.setTileCount(player.getTiles().size());
            panel.setPoints(null);
            panel.setActiveTurn(!finished && player == current);
            if (finished && winners.contains(player)) {
                panel.setWinner(true);
            }
        }

        Player shown = current;
        if (shown != null) {
            for (int i = 0; i < players.length; i++) {
                if (players[i] == shown) {
                    lastShownIndex = i;
                    break;
                }
            }
        } else if (players.length > 0) {
            if (lastShownIndex < 0 || lastShownIndex >= players.length) {
                lastShownIndex = 0;
            }
            shown = players[lastShownIndex];
        }

        if (shown != null) {
            PlayerProfile profile = model.getProfile(shown);
            hand.setPlayerName(finished ? "Partida terminada" : "Turno de " + shown.getName());
            hand.setAvatarPath(profile == null ? null : profile.getAvatarResourcePath());
            hand.setTiles(finished ? Collections.emptyList() : shown.getTiles());
            hand.setInputEnabled(!finished);
            hand.setSelectedTile(finished ? null : selected);
            hand.setTurnIndicator(!finished);
            hand.refresh();
        } else {
            hand.setPlayerName("Sin jugadores");
            hand.setAvatarPath(null);
            hand.setTiles(Collections.emptyList());
            hand.setInputEnabled(false);
            hand.setSelectedTile(null);
            hand.setTurnIndicator(false);
            hand.refresh();
        }

        view.setActionButtonsEnabled(!finished && model.canDraw(), !finished && model.canPass());

        String message = model.getStatusMessage();
        if (message == null || message.isEmpty()) {
            message = buildHelpMessage(current, selected, finished);
        }
        view.setStatusMessage(message);
        view.refreshView();
    }

    private String buildHelpMessage(Player current, Tile selected, boolean finished) {
        if (finished) {
            return "¡Partida terminada!";
        }
        String name = current != null ? current.getName() : "";
        if (model.canDraw()) {
            return "Turno de " + name + ": no tienes jugada, come del pozo.";
        }
        if (model.canPass()) {
            return "Turno de " + name + ": pozo vacío y sin jugada, pasa turno.";
        }
        if (selected != null) {
            return "Turno de " + name + ": toca el extremo del tablero (izquierda o derecha) para colocar " + selected + ".";
        }
        return "Turno de " + name + ": selecciona una ficha y toca el tablero.";
    }

    private void showResultsIfNeeded() {
        if (model == null || !model.isFinished() || resultsShownForCurrentMatch) {
            return;
        }
        resultsShownForCurrentMatch = true;
        view.getBoardComponent().setSelectedTile(null);
        view.getHandComponent().setInputEnabled(false);
        refreshView();

        MatchResultData data = buildResultData();
        activeResultsDialog = new frmResults(view, data, this::onRematchRequested, this::onExitRequested);
        view.showResultsDialog(activeResultsDialog);
    }

    private MatchResultData buildResultData() {
        Match match = model.getMatch();
        List<Player> winners = match.getWinners();
        List<String> winnerNames = new ArrayList<>();
        for (Player p : winners) {
            if (p != null) {
                winnerNames.add(p.getName());
            }
        }
        List<MatchResultData.PlayerResult> rows = new ArrayList<>();
        for (Player p : model.getPlayers()) {
            if (p == null) {
                continue;
            }
            PlayerProfile profile = model.getProfile(p);
            String avatarPath = profile == null ? null : profile.getAvatarResourcePath();
            rows.add(new MatchResultData.PlayerResult(
                    p.getName(),
                    avatarPath,
                    match.getPlayerPoints(p),
                    p.getTiles().size(),
                    winners.contains(p)));
        }
        return new MatchResultData(match.isBlocked(), winnerNames, match.getWinnerPoints(), rows);
    }
}
