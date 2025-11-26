package com.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    
    static {
        try {
            // Load MySQL driver for local development
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found. This is OK if using PostgreSQL in cloud.");
        }
    }
    
    public static Connection getConnection() throws SQLException {
        // First, try to use environment variables (for Render cloud)
        String cloudDbUrl = System.getenv("DATABASE_URL");
        String cloudDbUser = System.getenv("DB_USER");
        String cloudDbPassword = System.getenv("DB_PASSWORD");
        
        System.out.println("=== DATABASE CONNECTION DEBUG ===");
        System.out.println("DATABASE_URL: " + (cloudDbUrl != null ? "Set" : "Not set"));
        System.out.println("DB_USER: " + (cloudDbUser != null ? "Set" : "Not set"));
        System.out.println("=== END DEBUG ===");
        
        if (cloudDbUrl != null && cloudDbUser != null && cloudDbPassword != null) {
            // Cloud database connection (Render PostgreSQL)
            try {
                System.out.println("Connecting to cloud database...");
                return DriverManager.getConnection(cloudDbUrl, cloudDbUser, cloudDbPassword);
            } catch (SQLException e) {
                System.err.println("Cloud database connection failed: " + e.getMessage());
                // Fall back to local database
                System.out.println("Falling back to local database...");
            }
        }
        
        // Local development database (MySQL)
        String localUrl = "jdbc:mysql://localhost:3306/dmc_hotel_reservation_system";
        String localUser = "root";
        String localPassword = "root";
        
        System.out.println("Connecting to local database...");
        return DriverManager.getConnection(localUrl, localUser, localPassword);
    }
    
    public static void cleanup() {
        try {
            // This helps prevent the memory leak warning
            java.sql.DriverManager.deregisterDriver(java.sql.DriverManager.getDriver(
                "jdbc:mysql://localhost:3306/dmc_hotel_reservation_system"));
        } catch (SQLException e) {
            // Ignore - driver might already be deregistered
        }
    }
    
    // Helper method to check database type
    public static String getDatabaseType() {
        String cloudDbUrl = System.getenv("DATABASE_URL");
        if (cloudDbUrl != null && cloudDbUrl.contains("postgresql")) {
            return "PostgreSQL";
        }
        return "MySQL";
    }
}