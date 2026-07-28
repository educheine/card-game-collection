package com.cardgames.db;

import com.cardgames.model.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Data access for player profiles: creation, lookup, and currency/balance persistence. */
public class PlayerDAO {

    private static final long STARTING_BALANCE = 1000;

    private final Connection connection;

    public PlayerDAO() {
        this.connection = DatabaseManager.getInstance().getConnection();
    }

    public List<String> listPlayerNames() {
        List<String> names = new ArrayList<>();
        String sql = "SELECT name FROM players ORDER BY name COLLATE NOCASE";
        try (PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to list players", e);
        }
        return names;
    }

    public Optional<Player> findByName(String name) {
        String sql = "SELECT id, name, balance, peak_balance FROM players WHERE name = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to look up player", e);
        }
    }

    public Player createPlayer(String name) {
        String sql = "INSERT INTO players (name, balance, peak_balance, created_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setLong(2, STARTING_BALANCE);
            ps.setLong(3, STARTING_BALANCE);
            ps.setString(4, Instant.now().toString());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                int id = keys.getInt(1);
                return new Player(id, name, STARTING_BALANCE, STARTING_BALANCE);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to create player", e);
        }
    }

    public void saveBalance(Player player) {
        String sql = "UPDATE players SET balance = ?, peak_balance = ? WHERE id = ?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setLong(1, player.getBalance());
            ps.setLong(2, player.getPeakBalance());
            ps.setInt(3, player.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to save balance", e);
        }
    }

    public void recordGameResult(Player player, String game, long wager, long payout) {
        String sql = "INSERT INTO game_history (player_id, game, wager, payout, played_at) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, player.getId());
            ps.setString(2, game);
            ps.setLong(3, wager);
            ps.setLong(4, payout);
            ps.setString(5, Instant.now().toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to record game result", e);
        }
    }

    /** Deletes a player profile and their game history. Irreversible. */
    public void deletePlayerByName(String name) {
        Optional<Player> player = findByName(name);
        if (player.isEmpty()) {
            return;
        }
        int id = player.get().getId();
        try (PreparedStatement deleteHistory = connection.prepareStatement("DELETE FROM game_history WHERE player_id = ?");
             PreparedStatement deletePlayer = connection.prepareStatement("DELETE FROM players WHERE id = ?")) {
            deleteHistory.setInt(1, id);
            deleteHistory.executeUpdate();
            deletePlayer.setInt(1, id);
            deletePlayer.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Failed to delete player", e);
        }
    }

    private Player mapRow(ResultSet rs) throws SQLException {
        return new Player(rs.getInt("id"), rs.getString("name"), rs.getLong("balance"), rs.getLong("peak_balance"));
    }
}
