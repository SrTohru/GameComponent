package org.itson.mvc.Match;

import java.util.ArrayList;
import java.util.List;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.Match;
import org.itson.domaincomponent.domain.Player;
import org.itson.domaincomponent.domain.Pool;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;
import org.itson.domaincomponent.exceptions.MatchException;
import org.itson.game.PlayerProfile;

/**
 * Modelo del flujo de partida (sin Swing): construye la partida a partir de
 * los perfiles, expone las operaciones de juego (seleccionar, jugar, comer,
 * pasar) y mantiene un mensaje de estado para la vista.
 */
public class MatchModel {

    private final Match match;
    private final Player[] players;
    private final List<PlayerProfile> profiles;
    private Tile selectedTile;
    private String statusMessage = "";

    /**
     * Crea una partida nueva para los perfiles indicados y la inicia.
     *
     * @param profiles perfiles de los jugadores (2 a 4).
     * @param tilesPerPlayer fichas a repartir por jugador (1 a 7).
     * @throws IllegalArgumentException si la lista de perfiles no es válida.
     * @throws IllegalStateException si el dominio rechaza la configuración.
     */
    public MatchModel(List<PlayerProfile> profiles, int tilesPerPlayer) {
        if (profiles == null) {
            throw new IllegalArgumentException("La lista de perfiles no puede ser nula.");
        }
        if (profiles.size() < 2 || profiles.size() > 4) {
            throw new IllegalArgumentException("La partida debe tener entre 2 y 4 jugadores; se recibieron " + profiles.size() + ".");
        }
        this.profiles = new ArrayList<>(profiles);
        this.players = new Player[this.profiles.size()];
        for (int i = 0; i < players.length; i++) {
            PlayerProfile profile = this.profiles.get(i);
            if (profile == null) {
                throw new IllegalArgumentException("El perfil del jugador " + (i + 1) + " no puede ser nulo.");
            }
            players[i] = new Player(profile.getName());
        }
        this.match = new Match(players, Board.getInstance(), Pool.getInstance(), tilesPerPlayer);
        try {
            match.startMatch();
        } catch (MatchException ex) {
            throw new IllegalStateException(ex.getMessage(), ex);
        }
    }

    public Match getMatch() {
        return match;
    }

    public Player[] getPlayers() {
        return players;
    }

    public List<PlayerProfile> getProfiles() {
        return profiles;
    }

    public PlayerProfile getProfile(Player player) {
        for (int i = 0; i < players.length; i++) {
            if (players[i] == player) {
                return profiles.get(i);
            }
        }
        return null;
    }

    public Player getCurrentPlayer() {
        return match.getCurrentPlayer();
    }

    public Board getBoard() {
        return match.getBoard();
    }

    public Pool getPool() {
        return match.getPool();
    }

    public boolean hasPlayableTile(Player player) {
        return match.hasPlayableTile(player);
    }

    public void selectTile(Tile tile) {
        this.selectedTile = tile;
    }

    public Tile getSelectedTile() {
        return selectedTile;
    }

    /**
     * Intenta colocar la ficha seleccionada en el extremo indicado del tablero.
     * Si falla, conserva la selección y deja el motivo en el mensaje de estado.
     *
     * @param side extremo del tablero (izquierdo o derecho).
     * @return true si la jugada se realizó.
     */
    public boolean playSelected(BoardSide side) {
        Player current = match.getCurrentPlayer();
        if (current == null) {
            statusMessage = "No hay una partida en curso.";
            return false;
        }
        if (selectedTile == null) {
            statusMessage = "Selecciona una ficha primero.";
            return false;
        }
        Tile tile = selectedTile;
        String tileText = tile.toString();
        try {
            match.playTile(current, tile, side);
        } catch (MatchException ex) {
            statusMessage = ex.getMessage();
            return false;
        }
        selectedTile = null;
        if (match.isFinished()) {
            if (match.isBlocked()) {
                statusMessage = blockedMessage();
            } else {
                Player winner = match.getWinner();
                String winnerName = winner != null ? winner.getName() : current.getName();
                statusMessage = "¡Dominó! " + winnerName + " gana.";
            }
        } else {
            statusMessage = current.getName() + " colocó " + tileText;
        }
        return true;
    }

    /**
     * Toma una ficha del pozo para el jugador en turno (si las reglas lo permiten).
     *
     * @return true si comió una ficha.
     */
    public boolean draw() {
        Player current = match.getCurrentPlayer();
        if (current == null) {
            statusMessage = "No hay una partida en curso.";
            return false;
        }
        try {
            Tile drawn = match.drawTile(current);
            statusMessage = "Comiste " + drawn;
            return true;
        } catch (MatchException ex) {
            statusMessage = ex.getMessage();
            return false;
        }
    }

    /**
     * Pasa el turno del jugador actual (si no tiene jugada y el pozo está vacío).
     *
     * @return true si el turno pasó (o terminó la partida por tranca).
     */
    public boolean pass() {
        Player current = match.getCurrentPlayer();
        if (current == null) {
            statusMessage = "No hay una partida en curso.";
            return false;
        }
        String playerName = current.getName();
        try {
            match.passTurn();
        } catch (MatchException ex) {
            statusMessage = ex.getMessage();
            return false;
        }
        selectedTile = null;
        if (match.isFinished()) {
            statusMessage = blockedMessage();
        } else {
            statusMessage = playerName + " pasó turno";
        }
        return true;
    }

    public boolean canDraw() {
        Player current = match.getCurrentPlayer();
        return current != null && match.canDraw(current);
    }

    public boolean canPass() {
        Player current = match.getCurrentPlayer();
        return current != null && match.canPass(current);
    }

    public boolean isFinished() {
        return match.isFinished();
    }

    public boolean isBlocked() {
        return match.isBlocked();
    }

    public List<Player> getWinners() {
        return match.getWinners();
    }

    public int getPlayerPoints(Player player) {
        return match.getPlayerPoints(player);
    }

    public int getWinnerPoints() {
        return match.getWinnerPoints();
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage == null ? "" : statusMessage;
    }

    private String blockedMessage() {
        List<Player> winners = match.getWinners();
        List<String> names = new ArrayList<>();
        for (Player p : winners) {
            if (p != null) {
                names.add(p.getName());
            }
        }
        if (names.isEmpty()) {
            return "Tranca: la partida terminó bloqueada.";
        }
        if (names.size() == 1) {
            return "Tranca: gana " + names.get(0) + ".";
        }
        StringBuilder sb = new StringBuilder("Tranca: ganan ");
        for (int i = 0; i < names.size(); i++) {
            if (i > 0) {
                sb.append(i == names.size() - 1 ? " y " : ", ");
            }
            sb.append(names.get(i));
        }
        sb.append(".");
        return sb.toString();
    }
}
