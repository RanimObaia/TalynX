package com.emploi.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection manager.
 * Provides a single shared JDBC connection to MySQL.
 */
public class DatabaseConnection {

    // ── Configuration ── edit these to match your MySQL setup ──
    private static final String URL      = "jdbc:mysql://localhost:3306/emploi_platform?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER     = "root";
    private static final String PASSWORD = "";        // XAMPP default: empty password

    private static Connection instance;

    private DatabaseConnection() {}

    /**
     * Returns the singleton Connection, creating it if necessary.
     */
    public static Connection getInstance() throws SQLException {
        if (instance == null || instance.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                instance = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connection established.");
            } catch (ClassNotFoundException e) {
                throw new SQLException("MySQL JDBC Driver not found.", e);
            }
        }
        return instance;
    }

    /** Closes the connection (call on application exit). */
    public static void close() {
        try {
            if (instance != null && !instance.isClosed()) {
                instance.close();
                System.out.println("[DB] Connection closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
