package com.dao;

import com.model.Hotel;
import com.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HotelDAO {
    
    // Create new hotel
    public boolean createHotel(Hotel hotel) {
        String sql = "INSERT INTO hotels (owner_id, hotel_name, location, google_map_link, rating, " +
                    "description, contact_phone, contact_email, amenities, images, " +
                    "check_in_time, check_out_time, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, hotel.getOwnerId());
            stmt.setString(2, hotel.getHotelName());
            stmt.setString(3, hotel.getLocation());
            stmt.setString(4, hotel.getGoogleMapLink());
            stmt.setDouble(5, hotel.getRating());
            stmt.setString(6, hotel.getDescription());
            stmt.setString(7, hotel.getContactPhone());
            stmt.setString(8, hotel.getContactEmail());
            stmt.setString(9, hotel.getAmenities());
            stmt.setString(10, hotel.getImages());
            stmt.setTime(11, hotel.getCheckInTime());
            stmt.setTime(12, hotel.getCheckOutTime());
            stmt.setBoolean(13, hotel.isActive());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        hotel.setHotelId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating hotel: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    // Get all active hotels
    public List<Hotel> getAllHotels() {
        List<Hotel> hotels = new ArrayList<>();
        String sql = "SELECT * FROM hotels WHERE is_active = 1 ORDER BY hotel_name";        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                hotels.add(extractHotelFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all hotels: " + e.getMessage());
            e.printStackTrace();
        }
        return hotels;
    }
    
    // Get all hotels (including inactive - for admin)
    public List<Hotel> getAllHotelsWithInactive() {
        List<Hotel> hotels = new ArrayList<>();
        String sql = "SELECT * FROM hotels ORDER BY hotel_name";        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                hotels.add(extractHotelFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all hotels: " + e.getMessage());
            e.printStackTrace();
        }
        return hotels;
    }
    
    // Get hotel by ID
    public Hotel getHotelById(int hotelId) {
        Hotel hotel = null;
        String sql = "SELECT * FROM hotels WHERE hotel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                hotel = extractHotelFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting hotel by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return hotel;
    }
    
    // Get hotels by owner
    public List<Hotel> getHotelsByOwner(int ownerId) {
        List<Hotel> hotels = new ArrayList<>();
        String sql = "SELECT * FROM hotels WHERE owner_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, ownerId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                hotels.add(extractHotelFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting hotels by owner: " + e.getMessage());
            e.printStackTrace();
        }
        return hotels;
    }
    
    // Search hotels
    public List<Hotel> searchHotels(String searchKey) {
        List<Hotel> hotels = new ArrayList<>();
        String sql = "SELECT * FROM hotels WHERE (hotel_name LIKE ? OR location LIKE ? OR description LIKE ?) AND is_active = 1 ORDER BY rating DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            String searchPattern = "%" + searchKey + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                hotels.add(extractHotelFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching hotels: " + e.getMessage());
            e.printStackTrace();
        }
        return hotels;
    }
    
    // Update hotel
    public boolean updateHotel(Hotel hotel) {
        String sql = "UPDATE hotels SET hotel_name = ?, location = ?, google_map_link = ?, " +
                    "rating = ?, description = ?, contact_phone = ?, contact_email = ?, " +
                    "amenities = ?, images = ?, check_in_time = ?, check_out_time = ?, " +
                    "is_active = ? WHERE hotel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, hotel.getHotelName());
            stmt.setString(2, hotel.getLocation());
            stmt.setString(3, hotel.getGoogleMapLink());
            stmt.setDouble(4, hotel.getRating());
            stmt.setString(5, hotel.getDescription());
            stmt.setString(6, hotel.getContactPhone());
            stmt.setString(7, hotel.getContactEmail());
            stmt.setString(8, hotel.getAmenities());
            stmt.setString(9, hotel.getImages());
            stmt.setTime(10, hotel.getCheckInTime());
            stmt.setTime(11, hotel.getCheckOutTime());
            stmt.setBoolean(12, hotel.isActive());
            stmt.setInt(13, hotel.getHotelId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating hotel: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete hotel (soft delete)
    public boolean deleteHotel(int hotelId) {
        String sql = "UPDATE hotels SET is_active = 0 WHERE hotel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting hotel: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Check if hotel name already exists
    public boolean isHotelNameExists(String hotelName) {
        String sql = "SELECT COUNT(*) FROM hotels WHERE hotel_name = ? AND is_active = 1";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, hotelName);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking hotel name: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    // Get hotels by location
    public List<Hotel> getHotelsByLocation(String location) {
        List<Hotel> hotels = new ArrayList<>();
        String sql = "SELECT * FROM hotels WHERE location LIKE ? AND is_active = 1 ORDER BY rating DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + location + "%");
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                hotels.add(extractHotelFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting hotels by location: " + e.getMessage());
            e.printStackTrace();
        }
        return hotels;
    }
 // In HotelDAO class - add these methods:

 // Get hotels with pagination
 public List<Hotel> getHotelsWithPagination(int offset, int limit) {
     List<Hotel> hotels = new ArrayList<>();
     String sql = "SELECT * FROM hotels WHERE is_active = 1 ORDER BY hotel_name LIMIT ? OFFSET ?";
     
     try (Connection conn = DatabaseConnection.getConnection();
          PreparedStatement stmt = conn.prepareStatement(sql)) {
         
         stmt.setInt(1, limit);
         stmt.setInt(2, offset);
         ResultSet rs = stmt.executeQuery();
         
         while (rs.next()) {
             hotels.add(extractHotelFromResultSet(rs));
         }
     } catch (SQLException e) {
         System.err.println("Error getting hotels with pagination: " + e.getMessage());
         e.printStackTrace();
     }
     return hotels;
 }

 // Get total hotel count
 public int getTotalHotelCount() {
     String sql = "SELECT COUNT(*) FROM hotels WHERE is_active = 1";
     
     try (Connection conn = DatabaseConnection.getConnection();
          Statement stmt = conn.createStatement();
          ResultSet rs = stmt.executeQuery(sql)) {
         
         if (rs.next()) {
             return rs.getInt(1);
         }
     } catch (SQLException e) {
         System.err.println("Error getting total hotel count: " + e.getMessage());
         e.printStackTrace();
     }
     return 0;
 }
 public int getAssignedStaffCount(int hotelId) {
	    String sql = "SELECT COUNT(*) FROM users WHERE hotel_id = ? AND user_type IN ('hotel_manager', 'receptionist')";
	    
	    Connection conn = null;
	    PreparedStatement stmt = null;
	    ResultSet rs = null;
	    
	    try {
	        conn = getConnection();
	        if (conn == null) {
	            System.err.println("ERROR: Database connection is null in getAssignedStaffCount");
	            return 0; // Return 0 instead of crashing
	        }
	        
	        stmt = conn.prepareStatement(sql);
	        stmt.setInt(1, hotelId);
	        rs = stmt.executeQuery();
	        
	        if (rs.next()) {
	            return rs.getInt(1);
	        }
	    } catch (SQLException e) {
	        System.err.println("Error getting assigned staff count: " + e.getMessage());
	        e.printStackTrace();
	        return 0; // Return 0 on error
	    } finally {
	        // Close resources properly
	        try {
	            if (rs != null) rs.close();
	            if (stmt != null) stmt.close();
	            if (conn != null) conn.close();
	        } catch (SQLException e) {
	            System.err.println("Error closing resources: " + e.getMessage());
	        }
	    }
	    return 0;
	}
 private Connection getConnection() {
	// TODO Auto-generated method stub
	return null;
}

// Get featured hotels (highest rated)
 public List<Hotel> getFeaturedHotels(int limit) {
     List<Hotel> hotels = new ArrayList<>();
     String sql = "SELECT * FROM hotels WHERE is_active = 1 ORDER BY rating DESC LIMIT ?";
     
     try (Connection conn = DatabaseConnection.getConnection();
          PreparedStatement stmt = conn.prepareStatement(sql)) {
         
         stmt.setInt(1, limit);
         ResultSet rs = stmt.executeQuery();
         
         while (rs.next()) {
             hotels.add(extractHotelFromResultSet(rs));
         }
     } catch (SQLException e) {
         System.err.println("Error getting featured hotels: " + e.getMessage());
         e.printStackTrace();
     }
     return hotels;
 }

 // Update hotel rating
 public boolean updateHotelRating(int hotelId, double newRating) {
     String sql = "UPDATE hotels SET rating = ? WHERE hotel_id = ?";
     
     try (Connection conn = DatabaseConnection.getConnection();
          PreparedStatement stmt = conn.prepareStatement(sql)) {
         
         stmt.setDouble(1, newRating);
         stmt.setInt(2, hotelId);
         
         return stmt.executeUpdate() > 0;
     } catch (SQLException e) {
         System.err.println("Error updating hotel rating: " + e.getMessage());
         e.printStackTrace();
         return false;
     }
 }
    // Extract hotel from ResultSet
    private Hotel extractHotelFromResultSet(ResultSet rs) throws SQLException {
        Hotel hotel = new Hotel();
        hotel.setHotelId(rs.getInt("hotel_id"));
        hotel.setOwnerId(rs.getInt("owner_id"));
        hotel.setHotelName(rs.getString("hotel_name"));
        hotel.setLocation(rs.getString("location"));
        hotel.setGoogleMapLink(rs.getString("google_map_link"));
        hotel.setRating(rs.getDouble("rating"));
        hotel.setDescription(rs.getString("description"));
        hotel.setContactPhone(rs.getString("contact_phone"));
        hotel.setContactEmail(rs.getString("contact_email"));
        hotel.setAmenities(rs.getString("amenities"));
        hotel.setImages(rs.getString("images"));
        hotel.setCheckInTime(rs.getTime("check_in_time"));
        hotel.setCheckOutTime(rs.getTime("check_out_time"));
        hotel.setActive(rs.getBoolean("is_active"));
        hotel.setCreatedAt(rs.getTimestamp("created_at"));
        return hotel;
    }
}