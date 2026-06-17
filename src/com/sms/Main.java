package com.sms;

import com.sms.db.DatabaseConnection;
import com.sms.db.DatabaseInitializer;
import com.sms.ui.LoginFrame;
import java.sql.SQLException;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // Application can continue with the default Java look and feel.
                }

                try {
                    // Create required database tables before opening the login screen.
                    DatabaseInitializer.initializeDatabase();
                    DatabaseConnection.setDatabaseAvailable(true);
                } catch (SQLException ex) {
                    // If MySQL is unavailable, the app uses local storage for demo/testing.
                    DatabaseConnection.setDatabaseAvailable(false);
                }

                new LoginFrame().setVisible(true);
            }
        });
    }
}
