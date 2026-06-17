package com.sms.db;

import com.sms.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void initializeDatabase() throws SQLException {
        // Auto-setup keeps the project easier to run on a new system.
        loadDriver();
        createDatabase();
        createTablesAndDefaultData();
    }

    private static void loadDriver() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("MySQL JDBC Driver not found in project classpath.", ex);
        }
    }

    private static void createDatabase() throws SQLException {
        try (Connection con = DriverManager.getConnection(
                DatabaseConfig.SERVER_URL,
                DatabaseConfig.USERNAME,
                DatabaseConfig.PASSWORD);
             Statement st = con.createStatement()) {

            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DatabaseConfig.DB_NAME);
        }
    }

    private static void createTablesAndDefaultData() throws SQLException {
        try (Connection con = DatabaseConnection.getConnection();
             Statement st = con.createStatement()) {

            st.executeUpdate("CREATE TABLE IF NOT EXISTS admin ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "username VARCHAR(50) NOT NULL UNIQUE,"
                    + "password VARCHAR(100) NOT NULL,"
                    + "role VARCHAR(30) NOT NULL DEFAULT 'Admin')");

            st.executeUpdate("CREATE TABLE IF NOT EXISTS students ("
                    + "id INT AUTO_INCREMENT PRIMARY KEY,"
                    + "reg_no VARCHAR(50) NOT NULL UNIQUE,"
                    + "name VARCHAR(100) NOT NULL,"
                    + "father_name VARCHAR(100) NOT NULL,"
                    + "department VARCHAR(100) NOT NULL,"
                    + "semester INT NOT NULL,"
                    + "section VARCHAR(20) NOT NULL,"
                    + "email VARCHAR(120) NOT NULL,"
                    + "phone VARCHAR(20) NOT NULL,"
                    + "address VARCHAR(255),"
                    + "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,"
                    + "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP)");

            // Default account used for the login module.
            st.executeUpdate("INSERT IGNORE INTO admin (username, password, role) "
                    + "VALUES ('admin', 'admin123', 'Admin')");

            st.executeUpdate("INSERT IGNORE INTO students "
                    + "(reg_no, name, father_name, department, semester, section, email, phone, address) VALUES "
                    + "('L1F23BSSE0383', 'Muhammad Burhan', 'Muhammad Akram', 'BS Software Engineering', 5, 'A', 'burhan@example.com', '03001234567', 'Lahore, Pakistan')");
        }
    }
}
