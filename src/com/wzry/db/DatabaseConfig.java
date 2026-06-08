package com.wzry.db;

public final class DatabaseConfig {
    private DatabaseConfig() {}

    public static final String HOST = "localhost";
    public static final int PORT = 3306;
    public static final String DATABASE = "wzry";
    /** 可通过环境变量 WZRY_DB_USERNAME / WZRY_DB_PASSWORD 覆盖 */
    public static final String USERNAME = env("WZRY_DB_USERNAME", "root");
    /** 请按本地 MySQL 实际密码修改，或设置环境变量 WZRY_DB_PASSWORD */
    public static final String PASSWORD = env("WZRY_DB_PASSWORD", "your_password");

    private static String env(String key, String defaultValue) {
        String value = System.getenv(key);
        return value == null || value.isBlank() ? defaultValue : value;
    }

    public static String jdbcUrl() {
        return "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
                + "?useSSL=false&allowPublicKeyRetrieval=true"
                + "&serverTimezone=Asia/Shanghai&characterEncoding=utf8";
    }
}
