package com.sms.config;

public final class DatabaseConfig {
    public static final String DB_NAME = "student_management_system";
    public static final String SERVER_URL = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
    public static final String URL = "jdbc:mysql://localhost:3306/" + DB_NAME + "?useSSL=false&serverTimezone=UTC";
    public static final String USERNAME = "root";
    public static final String PASSWORD = "";

    private DatabaseConfig() {
        
    }
}
