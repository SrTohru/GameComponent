package org.itson.game;

import java.util.ArrayList;
import java.util.List;
import org.itson.domaincomponent.domain.Board;
import org.itson.domaincomponent.domain.Match;
import org.itson.domaincomponent.domain.Player;
import org.itson.domaincomponent.domain.Pool;
import org.itson.domaincomponent.domain.Tile;
import org.itson.domaincomponent.enums.BoardSide;
import org.itson.domaincomponent.exceptions.MatchException;

/**
 * Orquestador entre la UI y el dominio (esqueleto inicial; la feature match-flow lo completa).
 */
public class MatchGame {

    private final Match match;
    private final Player[] players;
    private final List<PlayerProfile> profiles;
    private Tile selectedTile;
    private String statusMessage = "";

    public MatchGame(List<PlayerProfile> profiles, int tilesPerPlayer) {
        this.profiles = new ArrayList<>(profiles);
        this.players = new Player[this.profiles.size()];
        for (int i = 0; i < players.length; i++) {
            players[i] = new Player(this.profiles.get(i).getName());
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

    public void selectTile(Tile tile) {
        this.selectedTile = tile;
    }

    public Tile getSelectedTile() {
        return selectedTile;
    }

    public boolean playSelected(BoardSide side) {
        Player current = match.getCurrentPlayer();
        if (current == null || selectedTile == null) {
            statusMessage = "Selecciona una ficha primero.";
            return false;
        }
        try {
            match.playTile(current, selectedTile, side);
            selectedTile = null;
            return true;
        } catch (MatchException ex) {
            statusMessage = ex.getMessage();
            return false;
        }
    }

    public boolean draw() {
        Player current = match.getCurrentPlayer();
        if (current == null) {
            return false;
        }
        try {
            Tile drawn = match.drawTile(current);
            statusMessage = "Comiste la ficha " + drawn;
            return true;
        } catch (MatchException ex) {
            statusMessage = ex.getMessage();
            return false;
        }
    }

    public boolean pass() {
        try {
            match.passTurn();
            return true;
        } catch (MatchException ex) {
            statusMessage = ex.getMessage();
            return false;
        }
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

    public String getStatusMessage() {
        return statusMessage;
    }

    public void setStatusMessage(String statusMessage) {
        this.statusMessage = statusMessage;
    }
}
