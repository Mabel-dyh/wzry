package com.wzry.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseManager {
    private static volatile boolean initialized;

    private DatabaseManager() {}

    public static synchronized void initialize() throws SQLException {
        if (initialized) {
            return;
        }
        ensureDatabaseExists();
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        username VARCHAR(50) NOT NULL UNIQUE,
                        password_hash VARCHAR(64) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
            stmt.execute("""
                    CREATE TABLE IF NOT EXISTS battle_records (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        user_id INT NOT NULL,
                        kills INT NOT NULL DEFAULT 0,
                        deaths INT NOT NULL DEFAULT 0,
                        result VARCHAR(10) NOT NULL,
                        played_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        CONSTRAINT fk_battle_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
                        INDEX idx_battle_user_time (user_id, played_at DESC)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
                    """);
        }
        initialized = true;
    }

    private static void ensureDatabaseExists() throws SQLException {
        String url = "jdbc:mysql://" + DatabaseConfig.HOST + ":" + DatabaseConfig.PORT
                + "/?useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=Asia/Shanghai&characterEncoding=utf8";
        try (Connection conn = DriverManager.getConnection(url, DatabaseConfig.USERNAME, DatabaseConfig.PASSWORD);
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE DATABASE IF NOT EXISTS " + DatabaseConfig.DATABASE
                    + " DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DatabaseConfig.jdbcUrl(), DatabaseConfig.USERNAME, DatabaseConfig.PASSWORD);
    }
}
