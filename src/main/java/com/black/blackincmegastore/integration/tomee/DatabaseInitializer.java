package com.black.blackincmegastore.integration.tomee;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private static final Object LOCK = new Object();
    private static boolean done = false;

    private DatabaseInitializer() {}

    public static void ensureDatabaseExists() {
        synchronized (LOCK) {          // دو DataSource هستن، فقط یک بار اجرا بشه
            if (done) return;

            String url      = EnvConfig.get("STORE_DB_URL");
            String user     = EnvConfig.get("STORE_DB_USER");
            String password = EnvConfig.get("STORE_DB_PASSWORD");

            // jdbc:postgresql://host:port/dbName?params
            int q = url.indexOf('?');
            String base  = q >= 0 ? url.substring(0, q) : url;
            String query = q >= 0 ? url.substring(q) : "";
            int slash    = base.lastIndexOf('/');
            String dbName   = base.substring(slash + 1);
            String adminUrl = base.substring(0, slash + 1) + "postgres" + query;

            try {
                Class.forName("org.postgresql.Driver");
                try (Connection c = DriverManager.getConnection(adminUrl, user, password);
                     PreparedStatement ps = c.prepareStatement(
                             "SELECT 1 FROM pg_database WHERE datname = ?")) {
                    ps.setString(1, dbName);
                    if (!ps.executeQuery().next()) {
                        try (Statement s = c.createStatement()) {
                            s.executeUpdate("CREATE DATABASE \"" + dbName.replace("\"", "\"\"") + "\"");
                        }
                    }
                }
                done = true;
            } catch (ClassNotFoundException | SQLException e) {
                throw new IllegalStateException(
                        "Could not connect to Postgres at " + adminUrl
                                + " or create database '" + dbName + "'", e);
            }
        }
    }

//    private static String require(String key) {
//        String v = System.getenv(key);
//        if (v == null || v.isBlank()) v = System.getProperty(key);
//        if (v == null || v.isBlank()) {
//            throw new IllegalStateException("Missing required env/property: " + key);
//        }
//        return v;
//    }
}