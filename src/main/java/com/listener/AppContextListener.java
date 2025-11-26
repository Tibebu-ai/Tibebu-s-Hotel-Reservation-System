package com.listener;
import com.util.DatabaseConnection;
import com.util.SampleDataGenerator;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("Hotel Reservation System Starting Up...");
        
        // Initialize any application-wide resources here
        try {
            // Test database connection
            var conn = DatabaseConnection.getConnection();
            if (conn != null) {
                System.out.println("Database connection established successfully");
                conn.close();
            }
            SampleDataGenerator.generateSampleData();
        } catch (Exception e) {
            System.err.println("Failed to initialize database connection: " + e.getMessage());
        }
        
        System.out.println("Hotel Reservation System Started Successfully");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("Hotel Reservation System Shutting Down...");
        
        // Clean up resources
        DatabaseConnection.cleanup();
        
        // Force cleanup of MySQL driver threads
        try {
            Class<?> clazz = Class.forName("com.mysql.cj.jdbc.AbandonedConnectionCleanupThread");
            java.lang.reflect.Method method = clazz.getMethod("checkedShutdown");
            method.invoke(null);
            System.out.println("MySQL connection cleanup thread stopped");
        } catch (Exception e) {
            // Ignore if cleanup thread doesn't exist or fails
        }
        
        System.out.println("Hotel Reservation System Shut Down Successfully");
    }
}
