package me.typical.elorating.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import me.typical.elorating.EloPlugin;
import me.typical.elorating.util.MessageUtil;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {

    private final HikariDataSource dataSource;

    public DatabaseManager(EloPlugin plugin) {
        File dbFile = new File(plugin.getDataFolder(), "elorating.db");
        plugin.getDataFolder().mkdirs();

        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlite:" + dbFile.getAbsolutePath());
        config.setMaximumPoolSize(1);
        config.setConnectionTestQuery("SELECT 1");
        config.setMaxLifetime(60000);
        config.setConnectionTimeout(10000);
        config.addDataSourceProperty("journal_mode", "WAL");
        config.addDataSourceProperty("synchronous", "NORMAL");

        this.dataSource = new HikariDataSource(config);
        createTables();
        MessageUtil.info("Database initialized successfully.");
    }

    private void createTables() {
        try (Connection conn = dataSource.getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS player_data (
                        uuid TEXT PRIMARY KEY,
                        elo INTEGER NOT NULL DEFAULT 1000,
                        wins INTEGER NOT NULL DEFAULT 0,
                        losses INTEGER NOT NULL DEFAULT 0,
                        streak INTEGER NOT NULL DEFAULT 0,
                        lock_until INTEGER NOT NULL DEFAULT 0
                    )
                    """);

            stmt.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS match_history (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        player_uuid TEXT NOT NULL,
                        opponent_uuid TEXT NOT NULL,
                        elo_change INTEGER NOT NULL,
                        timestamp INTEGER NOT NULL,
                        won INTEGER NOT NULL DEFAULT 0
                    )
                    """);

            stmt.executeUpdate("CREATE INDEX IF NOT EXISTS idx_match_player ON match_history(player_uuid, timestamp DESC)");
        } catch (SQLException e) {
            MessageUtil.severe("Failed to create database tables: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }

    public void close() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            MessageUtil.info("Database connection pool closed.");
        }
    }
}
