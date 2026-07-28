package com.cardgames.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Reads the leaderboard: every known player ranked by their all-time peak balance. */
public class LeaderboardDAO {

    private final Connection connection;

    public LeaderboardDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    public List<LeaderboardEntry> getLeaderboard() {
        String sql = """
            SELECT p.name AS name,
                   p.peak_balance AS peak_balance,
                   p.balance AS balance,
                   (SELECT COUNT(*) FROM game_history gh WHERE gh.player_id = p.id) AS games_played
            FROM players p
            ORDER BY p.peak_balance DESC, p.name COLLATE NOCASE
            """;
        List<LeaderboardEntry> entries = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                entries.add(new LeaderboardEntry(
                        rs.getString("name"),
                        rs.getLong("peak_balance"),
                        rs.getLong("balance"),
                        rs.getInt("games_played")
                ));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to load leaderboard", e);
        }
        return entries;
    }
}
