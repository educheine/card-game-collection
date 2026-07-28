package com.cardgames.db;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Owns the single SQLite connection used by the whole application and creates the schema on first run. */
public final class DatabaseManager {

    private static final String DB_DIR_NAME = ".cardgames";
    private static final String DB_FILE_NAME = "cardgames.db";

    private static DatabaseManager instance;

    private final Connection connection;

    private DatabaseManager() {
        try {
            Path dbDir = Path.of(System.getProperty("user.home"), DB_DIR_NAME);
            java.nio.file.Files.createDirectories(dbDir);
            Path dbFile = dbDir.resolve(DB_FILE_NAME);
            connection = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
            initSchema();
        } catch (Exception e) {
            throw new IllegalStateException("Failed to initialize the database", e);
        }
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }

    private void initSchema() throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute("""
                CREATE TABLE IF NOT EXISTS players (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    name TEXT NOT NULL UNIQUE,
                    balance INTEGER NOT NULL,
                    peak_balance INTEGER NOT NULL,
                    created_at TEXT NOT NULL
                )
                """);
            statement.execute("""
                CREATE TABLE IF NOT EXISTS game_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    player_id INTEGER NOT NULL,
                    game TEXT NOT NULL,
                    wager INTEGER NOT NULL,
                    payout INTEGER NOT NULL,
                    played_at TEXT NOT NULL,
                    FOREIGN KEY(player_id) REFERENCES players(id)
                )
                """);
        }
    }
}
