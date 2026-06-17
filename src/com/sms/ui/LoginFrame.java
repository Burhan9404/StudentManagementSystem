package com.sms.ui;

import com.sms.dao.LoginDAO;
import com.sms.model.User;
import com.sms.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

public class LoginFrame extends BaseFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private final LoginDAO loginDAO;

    public LoginFrame() {
        super("Student Management System - Login");
        this.loginDAO = new LoginDAO();
        buildUI();
        applyCommonSettings(460, 330);
    }

    private void buildUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(lightColor);

        JPanel formPanel = createCardPanel();
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = createTitleLabel("Student Management System");
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(titleLabel, gbc);

        JLabel subtitle = new JLabel("Admin Login");
        subtitle.setForeground(new Color(100, 100, 100));
        subtitle.setHorizontalAlignment(JLabel.CENTER);
        gbc.gridy = 1;
        formPanel.add(subtitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Username"), gbc);

        usernameField = new JTextField(18);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        formPanel.add(new JLabel("Password"), gbc);

        passwordField = new JPasswordField(18);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        JButton loginButton = createButton("Login");
        loginButton.addActionListener(e -> performLogin());
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        formPanel.add(loginButton, gbc);

        JLabel hint = new JLabel("Default: admin / admin123");
        hint.setForeground(new Color(120, 120, 120));
        hint.setHorizontalAlignment(JLabel.CENTER);
        gbc.gridy = 5;
        formPanel.add(hint, gbc);

        mainPanel.setBorder(javax.swing.BorderFactory.createEmptyBorder(25, 30, 25, 30));
        mainPanel.add(formPanel, BorderLayout.CENTER);
        setContentPane(mainPanel);
    }

    private void performLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (ValidationUtil.isEmpty(username) || ValidationUtil.isEmpty(password)) {
            showMessage("Validation Error", "Username and password are required.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            User user = loginDAO.validateLogin(username, password);
            if (user != null) {
                showMessage("Success", "Login successful. Welcome " + user.getUsername() + "!", JOptionPane.INFORMATION_MESSAGE);
                new DashboardFrame(user).setVisible(true);
                dispose();
            } else {
                showMessage("Login Failed", "Invalid username or password.", JOptionPane.ERROR_MESSAGE);
            }
        } catch (SQLException ex) {
            showMessage("Database Error", ex.getMessage(), JOptionPane.ERROR_MESSAGE);
        }
    }
}
