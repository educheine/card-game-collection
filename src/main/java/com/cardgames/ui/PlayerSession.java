package com.cardgames.ui;

import com.cardgames.db.PlayerDAO;
import com.cardgames.model.Player;

/** Holds the currently active player profile for the running application instance. */
public final class PlayerSession {

    private static Player currentPlayer;
    private static final PlayerDAO PLAYER_DAO = new PlayerDAO();

    private PlayerSession() {
    }

    public static Player getCurrentPlayer() {
        if (currentPlayer == null) {
            throw new IllegalStateException("No player is logged in");
        }
        return currentPlayer;
    }

    public static void setCurrentPlayer(Player player) {
        currentPlayer = player;
    }

    public static boolean hasPlayer() {
        return currentPlayer != null;
    }

    /** Applies a balance change and immediately persists it, keeping the leaderboard's peak balance in sync. */
    public static void adjustBalance(long delta, String game, long wager, long payout) {
        currentPlayer.adjustBalance(delta);
        PLAYER_DAO.saveBalance(currentPlayer);
        PLAYER_DAO.recordGameResult(currentPlayer, game, wager, payout);
    }
}
