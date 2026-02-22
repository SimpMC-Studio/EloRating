package me.typical.elorating.database;

import me.typical.elorating.model.PlayerData;
import me.typical.elorating.util.MessageUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class PlayerRepository {

    private final DatabaseManager db;
    private final int defaultElo;

    public PlayerRepository(DatabaseManager db, int defaultElo) {
        this.db = db;
        this.defaultElo = defaultElo;
    }

    /**
     * Gets player data, creating a new record with defaults if not present.
     */
    public PlayerData getOrCreate(UUID uuid) {
        return get(uuid).orElseGet(() -> {
            PlayerData data = new PlayerData(uuid, defaultElo, 0, 0, 0, 0L);
            save(data);
            return data;
        });
    }

    public Optional<PlayerData> get(UUID uuid) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT elo, wins, losses, streak, lock_until FROM player_data WHERE uuid = ?")) {
            ps.setString(1, uuid.toString());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.of(new PlayerData(
                        uuid,
                        rs.getInt("elo"),
                        rs.getInt("wins"),
                        rs.getInt("losses"),
                        rs.getInt("streak"),
                        rs.getLong("lock_until")
                ));
            }
        } catch (SQLException e) {
            MessageUtil.severe("Failed to fetch player data for " + uuid + ": " + e.getMessage());
        }
        return Optional.empty();
    }

    public void save(PlayerData data) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("""
                     INSERT INTO player_data (uuid, elo, wins, losses, streak, lock_until)
                     VALUES (?, ?, ?, ?, ?, ?)
                     ON CONFLICT(uuid) DO UPDATE SET
                         elo = excluded.elo,
                         wins = excluded.wins,
                         losses = excluded.losses,
                         streak = excluded.streak,
                         lock_until = excluded.lock_until
                     """)) {
            ps.setString(1, data.uuid().toString());
            ps.setInt(2, data.elo());
            ps.setInt(3, data.wins());
            ps.setInt(4, data.losses());
            ps.setInt(5, data.streak());
            ps.setLong(6, data.lockUntil());
            ps.executeUpdate();
        } catch (SQLException e) {
            MessageUtil.severe("Failed to save player data for " + data.uuid() + ": " + e.getMessage());
        }
    }

    /**
     * Returns top N players sorted by elo descending.
     */
    public List<PlayerData> getTopPlayers(int limit) {
        List<PlayerData> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT uuid, elo, wins, losses, streak, lock_until FROM player_data ORDER BY elo DESC LIMIT ?")) {
            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new PlayerData(
                        UUID.fromString(rs.getString("uuid")),
                        rs.getInt("elo"),
                        rs.getInt("wins"),
                        rs.getInt("losses"),
                        rs.getInt("streak"),
                        rs.getLong("lock_until")
                ));
            }
        } catch (SQLException e) {
            MessageUtil.severe("Failed to fetch top players: " + e.getMessage());
        }
        return list;
    }

    public void resetElo(UUID uuid, int defaultEloValue) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE player_data SET elo = ?, wins = 0, losses = 0, streak = 0, lock_until = 0 WHERE uuid = ?")) {
            ps.setInt(1, defaultEloValue);
            ps.setString(2, uuid.toString());
            ps.executeUpdate();
        } catch (SQLException e) {
            MessageUtil.severe("Failed to reset elo for " + uuid + ": " + e.getMessage());
        }
    }
}
