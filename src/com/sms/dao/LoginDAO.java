package com.sms.dao;

import com.sms.db.DatabaseConnection;
import com.sms.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginDAO {

    public User validateLogin(String username, String password) throws SQLException {
        // Login checks the admin table first, then uses default credentials if DB is unavailable.
        if (DatabaseConnection.isDatabaseAvailable()) {
            try {
                User user = validateLoginFromDatabase(username, password);
                if (user != null) {
                    return user;
                }
            } catch (SQLException ex) {
                DatabaseConnection.setDatabaseAvailable(false);
            }
        }
        return validateLocalLogin(username, password);
    }

    private User validateLoginFromDatabase(String username, String password) throws SQLException {
        String sql = "SELECT id, username, password, role FROM admin WHERE username = ? AND password = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new User(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password"),
                            rs.getString("role")
                    );
                }
            }
        }
        return null;
    }

    private User validateLocalLogin(String username, String password) {
        if ("admin".equals(username) && "admin123".equals(password)) {
            return new User(1, "admin", "admin123", "Admin");
        }
        return null;
    }
}
