package me.typical.elorating.database;

import me.typical.elorating.model.MatchRecord;
import me.typical.elorating.util.MessageUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class MatchRepository {

    private final DatabaseManager db;

    public MatchRepository(DatabaseManager db) {
        this.db = db;
    }

    public void save(MatchRecord record) {
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("""
                     INSERT INTO match_history (player_uuid, opponent_uuid, elo_change, timestamp, won)
                     VALUES (?, ?, ?, ?, ?)
                     """)) {
            ps.setString(1, record.playerUuid().toString());
            ps.setString(2, record.opponentUuid().toString());
            ps.setInt(3, record.eloChange());
            ps.setLong(4, record.timestamp());
            ps.setInt(5, record.won() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            MessageUtil.severe("Failed to save match record: " + e.getMessage());
        }
    }

    /**
     * Returns the last {@code limit} matches for the given player, newest first.
     */
    public List<MatchRecord> getHistory(UUID playerUuid, int limit) {
        List<MatchRecord> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement("""
                     SELECT id, opponent_uuid, elo_change, timestamp, won
                     FROM match_history
                     WHERE player_uuid = ?
                     ORDER BY timestamp DESC
                     LIMIT ?
                     """)) {
            ps.setString(1, playerUuid.toString());
            ps.setInt(2, limit);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new MatchRecord(
                        rs.getLong("id"),
                        playerUuid,
                        UUID.fromString(rs.getString("opponent_uuid")),
                        rs.getInt("elo_change"),
                        rs.getLong("timestamp"),
                        rs.getInt("won") == 1
                ));
            }
        } catch (SQLException e) {
            MessageUtil.severe("Failed to fetch match history for " + playerUuid + ": " + e.getMessage());
        }
        return list;
    }
}
