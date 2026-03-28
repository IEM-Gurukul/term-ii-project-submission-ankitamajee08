package com.grocery.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton database connection manager for SQLite.
 */
public class DBConnection {

    private static final String URL = "jdbc:sqlite:grocery.db";
    private static Connection connection = null;

    private DBConnection() {
        // Enforce Singleton
    }

    /**
     * Gets a new active database connection.
     * Uses unique connections to avoid try-with-resources closing conflicts.
     */
    public static synchronized Connection getConnection() {
        try {
            // SQLite JDBC driver will create the file if it doesn't exist
            Connection newConnection = DriverManager.getConnection(URL);
            
            // Enable foreign keys
            newConnection.createStatement().execute("PRAGMA foreign_keys = ON;");
            return newConnection;
        } catch (SQLException e) {
            System.err.println("❌ Database Connection Failed: " + e.getMessage());
            throw new RuntimeException("Could not connect to the database", e);
        }
    }

    /**
     * Maintained for backwards compatibility, but closing is handled organically by try-with-resources now.
     */
    public static synchronized void closeConnection() {
        // No-Op since connections are independently closed in DAOs
    }
}
