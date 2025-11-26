package com.dao;

import com.model.User;
import com.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    
    public User authenticateUser(String username, String password) {
        User user = null;
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND is_active = 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            stmt.setString(2, password);
            
            System.out.println("=== LOGIN ATTEMPT ===");
            System.out.println("Username: " + username);
            System.out.println("Password: " + password);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                user = extractUserFromResultSet(rs);
                System.out.println("Login SUCCESS - User found: " + user.getFirstName() + " " + user.getLastName());
                System.out.println("User Type: " + user.getUserType());
                System.out.println("Status: " + user.isActive());
            } else {
                System.out.println("Login FAILED - No user found with these credentials");
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
            e.printStackTrace();
        }
        return user;
    }
    
    public boolean createUser(User user) {
        String sql = "INSERT INTO users (username, password, email, first_name, last_name, phone, address, user_type, hotel_id, is_active, created_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Check if username already exists
            if (isUsernameExists(user.getUsername())) {
                System.out.println("Registration failed: Username already exists - " + user.getUsername());
                return false;
            }
            
            // Check if email already exists
            if (isEmailExists(user.getEmail())) {
                System.out.println("Registration failed: Email already exists - " + user.getEmail());
                return false;
            }
            
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword()); // Store as plain text for now
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getFirstName());
            stmt.setString(5, user.getLastName());
            stmt.setString(6, user.getPhone());
            stmt.setString(7, user.getAddress());
            stmt.setString(8, user.getUserType());
            
            if (user.getHotelId() != null) {
                stmt.setInt(9, user.getHotelId());
            } else {
                stmt.setNull(9, Types.INTEGER);
            }
            
            stmt.setBoolean(10, user.isActive());
            stmt.setTimestamp(11, new Timestamp(System.currentTimeMillis()));
            
            int result = stmt.executeUpdate();
            System.out.println("Registration SUCCESS - User created: " + user.getUsername() + ", rows affected: " + result);
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error creating user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private boolean isUsernameExists(String username) {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private boolean isEmailExists(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT * FROM users ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                users.add(extractUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }
    
    public User getUserById(int userId) {
        User user = null;
        String sql = "SELECT * FROM users WHERE user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                user = extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return user;
    }
    
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET first_name = ?, last_name = ?, email = ?, phone = ?, address = ?, " +
                    "user_type = ?, hotel_id = ?, is_active = ? WHERE user_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, user.getFirstName());
            stmt.setString(2, user.getLastName());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPhone());
            stmt.setString(5, user.getAddress());
            stmt.setString(6, user.getUserType());
            
            if (user.getHotelId() != null) {
                stmt.setInt(7, user.getHotelId());
            } else {
                stmt.setNull(7, Types.INTEGER);
            }
            
            stmt.setBoolean(8, user.isActive());
            stmt.setInt(9, user.getUserId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setEmail(rs.getString("email"));
        user.setFirstName(rs.getString("first_name"));
        user.setLastName(rs.getString("last_name"));
        user.setPhone(rs.getString("phone"));
        user.setAddress(rs.getString("address"));
        user.setUserType(rs.getString("user_type"));
        user.setHotelId(rs.getInt("hotel_id"));
        if (rs.wasNull()) {
            user.setHotelId(null);
        }
        user.setActive(rs.getBoolean("is_active"));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        return user;
    }
    
    // Debug method to print all users
    public void printAllUsers() {
        List<User> users = getAllUsers();
        System.out.println("=== ALL USERS IN DATABASE ===");
        for (User user : users) {
            System.out.println("ID: " + user.getUserId() + 
                             ", Username: " + user.getUsername() + 
                             ", Name: " + user.getFirstName() + " " + user.getLastName() +
                             ", Email: " + user.getEmail() + 
                             ", Type: " + user.getUserType() + 
                             ", Active: " + user.isActive() +
                             ", Hotel ID: " + user.getHotelId());
        }
        System.out.println("=== END USER LIST ===");
    }
 // Add these methods to your existing UserDAO class

    public List<User> getStaffByHotelId(int hotelId) {
        List<User> staff = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE hotel_id = ? AND user_type IN ('hotel_manager', 'hotel_staff') AND is_active = 1 ORDER BY first_name, last_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                staff.add(extractUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting staff by hotel ID: " + e.getMessage());
            e.printStackTrace();
        }
        return staff;
    }

    public List<User> getAvailableStaff() {
        List<User> availableStaff = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE (hotel_id IS NULL OR hotel_id = 0) AND user_type IN ('hotel_manager', 'hotel_staff') AND is_active = 1 ORDER BY first_name, last_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                availableStaff.add(extractUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting available staff: " + e.getMessage());
            e.printStackTrace();
        }
        return availableStaff;
    }

    public boolean assignStaffToHotel(int staffId, int hotelId) {
        String sql = "UPDATE users SET hotel_id = ? WHERE user_id = ? AND user_type IN ('hotel_manager', 'hotel_staff')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            stmt.setInt(2, staffId);
            
            int result = stmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error assigning staff to hotel: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean unassignStaffFromHotel(int staffId) {
        String sql = "UPDATE users SET hotel_id = NULL WHERE user_id = ? AND user_type IN ('hotel_manager', 'hotel_staff')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, staffId);
            
            int result = stmt.executeUpdate();
            return result > 0;
        } catch (SQLException e) {
            System.err.println("Error unassigning staff from hotel: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // Optional: Get all staff members (both assigned and unassigned)
    public List<User> getAllStaff() {
        List<User> staff = new ArrayList<>();
        String sql = "SELECT * FROM users WHERE user_type IN ('hotel_manager', 'hotel_staff') AND is_active = 1 ORDER BY first_name, last_name";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                staff.add(extractUserFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all staff: " + e.getMessage());
            e.printStackTrace();
        }
        return staff;
    }
 // Add this method to your UserDAO class
    public void debugUserTable() {
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM users")) {
            
            System.out.println("=== CURRENT USERS IN DATABASE ===");
            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();
            
            // Print column headers
            for (int i = 1; i <= columnCount; i++) {
                System.out.print(meta.getColumnName(i) + " | ");
            }
            System.out.println();
            
            // Print data
            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(rs.getString(i) + " | ");
                }
                System.out.println();
            }
            System.out.println("=== END USER TABLE ===");
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}