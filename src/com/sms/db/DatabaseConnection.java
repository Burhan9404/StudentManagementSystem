package com.sms.db;

import com.sms.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static boolean databaseAvailable = false;

    public static Connection getConnection() throws SQLException {
        try {
            // JDBC driver is loaded explicitly so connection errors are easier to identify.
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC Driver not found in classpath.", ex);
        }
        return DriverManager.getConnection(DatabaseConfig.URL, DatabaseConfig.USERNAME, DatabaseConfig.PASSWORD);
    }

    public static boolean testConnection() {
        try (Connection connection = getConnection()) {
            return connection != null && !connection.isClosed();
        } catch (SQLException ex) {
            return false;
        }
    }

    public static boolean isDatabaseAvailable() {
        return databaseAvailable;
    }

    public static void setDatabaseAvailable(boolean available) {
        // This flag controls whether DAOs use MySQL or the local fallback store.
        databaseAvailable = available;
    }
}
