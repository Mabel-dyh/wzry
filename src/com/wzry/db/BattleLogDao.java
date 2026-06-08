package com.wzry.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public final class BattleLogDao {
    private BattleLogDao() {}

    public static void saveBattle(int userId, int kills, int deaths, boolean won) throws SQLException {
        String sql = "INSERT INTO battle_records (user_id, kills, deaths, result) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, kills);
            ps.setInt(3, deaths);
            ps.setString(4, won ? "WIN" : "LOSE");
            ps.executeUpdate();
        }
    }

    public static List<BattleRecord> listRecentByUser(int userId, int limit) throws SQLException {
        String sql = """
                SELECT id, kills, deaths, result, played_at
                FROM battle_records
                WHERE user_id = ?
                ORDER BY played_at DESC
                LIMIT ?
                """;
        List<BattleRecord> records = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("played_at");
                    LocalDateTime playedAt = ts == null ? LocalDateTime.now() : ts.toLocalDateTime();
                    records.add(new BattleRecord(
                            rs.getInt("id"),
                            rs.getInt("kills"),
                            rs.getInt("deaths"),
                            rs.getString("result"),
                            playedAt));
                }
            }
        }
        return records;
    }
}
