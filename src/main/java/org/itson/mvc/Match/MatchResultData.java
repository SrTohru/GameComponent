package org.itson.mvc.Match;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Datos ya calculados de la partida terminada que consume la vista de
 * resultados (frmResults). No contiene lógica de dominio.
 */
public class MatchResultData {

    private final boolean blocked;
    private final List<String> winnerNames;
    private final int winnerPoints;
    private final List<PlayerResult> players;

    public MatchResultData(boolean blocked, List<String> winnerNames, int winnerPoints, List<PlayerResult> players) {
        this.blocked = blocked;
        this.winnerNames = winnerNames == null ? Collections.emptyList() : new ArrayList<>(winnerNames);
        this.winnerPoints = winnerPoints;
        this.players = players == null ? Collections.emptyList() : new ArrayList<>(players);
    }

    public boolean isBlocked() {
        return blocked;
    }

    public List<String> getWinnerNames() {
        return Collections.unmodifiableList(winnerNames);
    }

    public int getWinnerPoints() {
        return winnerPoints;
    }

    public List<PlayerResult> getPlayers() {
        return Collections.unmodifiableList(players);
    }

    /** Fila de resultado de un jugador. */
    public static class PlayerResult {

        private final String name;
        private final String avatarResourcePath;
        private final int remainingPoints;
        private final int remainingTiles;
        private final boolean winner;

        public PlayerResult(String name, String avatarResourcePath, int remainingPoints, int remainingTiles, boolean winner) {
            this.name = name;
            this.avatarResourcePath = avatarResourcePath;
            this.remainingPoints = remainingPoints;
            this.remainingTiles = remainingTiles;
            this.winner = winner;
        }

        public String getName() {
            return name;
        }

        public String getAvatarResourcePath() {
            return avatarResourcePath;
        }

        public int getRemainingPoints() {
            return remainingPoints;
        }

        public int getRemainingTiles() {
            return remainingTiles;
        }

        public boolean isWinner() {
            return winner;
        }
    }
}
