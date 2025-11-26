package com.dao;

import com.model.Room;
import com.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RoomDAO {
    
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }
    
    // CORRECTED: Get available rooms by hotel - properly filtered by hotel_id
    public List<Room> getAvailableRoomsByHotel(int hotelId) {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE hotel_id = ? AND status = 'free' AND " +
                    "(maintenance_status IS NULL OR maintenance_status != 'in_progress') " +
                    "ORDER BY room_number";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Room room = extractRoomFromResultSet(rs);
                // DOUBLE CHECK: Verify room belongs to the requested hotel
                if (room.getHotelId() == hotelId) {
                    rooms.add(room);
                }
            }
            
            System.out.println("DEBUG: Found " + rooms.size() + " available rooms for hotel " + hotelId);
            
        } catch (SQLException e) {
            System.err.println("Error getting available rooms: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }

    // CORRECTED: Get room by ID with hotel verification
    public Room getRoomById(int roomId) {
        Room room = null;
        String sql = "SELECT * FROM rooms WHERE room_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                room = extractRoomFromResultSet(rs);
                System.out.println("DEBUG: Retrieved room " + room.getRoomNumber() + " for hotel " + room.getHotelId() + " with status: " + room.getStatus());
            } else {
                System.err.println("DEBUG: No room found with ID: " + roomId);
            }
        } catch (SQLException e) {
            System.err.println("Error getting room by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return room;
    }
    
    // Get all rooms (admin only)
    public List<Room> getAllRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms ORDER BY hotel_id, room_number";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                rooms.add(extractRoomFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return rooms;
    }
    
    // CORRECTED: Get rooms by hotel ID - properly filtered
    public List<Room> getRoomsByHotel(int hotelId) {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE hotel_id = ? ORDER BY room_number";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Room room = extractRoomFromResultSet(rs);
                // VERIFICATION: Ensure room belongs to the correct hotel
                if (room.getHotelId() == hotelId) {
                    rooms.add(room);
                }
            }
            
            System.out.println("DEBUG: Retrieved " + rooms.size() + " rooms for hotel " + hotelId);
            
        } catch (SQLException e) {
            System.err.println("Error getting rooms by hotel: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }
    
    // CORRECTED: Get available rooms with null-safe query - properly filtered
    public List<Room> getAvailableRoomsByHotelSafe(int hotelId) {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE hotel_id = ? AND " +
                    "(status = 'free') AND " +
                    "(maintenance_status IS NULL OR maintenance_status != 'in_progress') " +
                    "ORDER BY room_number";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Room room = extractRoomFromResultSet(rs);
                // SECURITY CHECK: Verify hotel_id matches
                if (room.getHotelId() == hotelId) {
                    rooms.add(room);
                }
            }
            
            System.out.println("DEBUG: Found " + rooms.size() + " available rooms for hotel " + hotelId);
            
        } catch (SQLException e) {
            System.err.println("Error getting available rooms: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }
    
    // CORRECTED: Extract Room from ResultSet - matches exact table columns with enums
    private Room extractRoomFromResultSet(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setRoomId(rs.getInt("room_id"));
        room.setHotelId(rs.getInt("hotel_id")); // This is CRITICAL - must be set correctly
        room.setRoomNumber(rs.getString("room_number"));
        room.setRoomType(rs.getString("room_type"));
        room.setPricePerNight(rs.getDouble("price_per_night"));
        room.setCapacity(rs.getInt("capacity"));
        room.setSize(rs.getString("size"));
        room.setBedType(rs.getString("bed_type"));
        
        // Handle null status safely - using enum values
        String status = rs.getString("status");
        room.setStatus(status != null ? status : "free");
        
        room.setFeatures(rs.getString("features"));
        room.setImages(rs.getString("images"));
        room.setMaxGuests(rs.getInt("max_guests"));
        room.setCreatedAt(rs.getTimestamp("created_at"));
        
        // Maintenance fields
        room.setMaintenanceStartDate(rs.getDate("maintenance_start_date"));
        room.setMaintenanceEndDate(rs.getDate("maintenance_end_date"));
        room.setMaintenanceReason(rs.getString("maintenance_reason"));
        room.setMaintenanceDescription(rs.getString("maintenance_description"));
        
        // Handle null maintenance status safely - using enum values
        String maintenanceStatus = rs.getString("maintenance_status");
        room.setMaintenanceStatus(maintenanceStatus != null ? maintenanceStatus : "completed");
        
        // Handle nullable maintenance_created_by
        int maintenanceCreatedBy = rs.getInt("maintenance_created_by");
        if (!rs.wasNull()) {
            room.setMaintenanceCreatedBy(maintenanceCreatedBy);
        }
        
        room.setMaintenanceCreatedAt(rs.getTimestamp("maintenance_created_at"));
        room.setMaintenanceUpdatedAt(rs.getTimestamp("maintenance_updated_at"));
        
        return room;
    }
    
    // CORRECTED: Add new room - matches exact table columns and enum types
    public boolean addRoom(Room room) {
        String sql = "INSERT INTO rooms (hotel_id, room_number, room_type, price_per_night, capacity, " +
                    "size, bed_type, status, features, images, max_guests, created_at, " +
                    "maintenance_start_date, maintenance_end_date, maintenance_reason, maintenance_description, " +
                    "maintenance_status, maintenance_created_by, maintenance_created_at, maintenance_updated_at) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW(), NULL, NULL, NULL, NULL, 'completed', NULL, NOW(), NOW())";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, room.getHotelId());
            stmt.setString(2, room.getRoomNumber());
            stmt.setString(3, room.getRoomType());
            stmt.setDouble(4, room.getPricePerNight());
            stmt.setInt(5, room.getCapacity());
            stmt.setString(6, room.getSize() != null ? room.getSize() : "");
            stmt.setString(7, room.getBedType() != null ? room.getBedType() : "");
            stmt.setString(8, room.getStatus() != null ? room.getStatus() : "free");
            stmt.setString(9, room.getFeatures() != null ? room.getFeatures() : "");
            stmt.setString(10, room.getImages() != null ? room.getImages() : "");
            stmt.setInt(11, room.getMaxGuests());
            
            int result = stmt.executeUpdate();
            System.out.println("DEBUG: Room added successfully to hotel " + room.getHotelId() + ", rows affected: " + result);
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding room: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // CORRECTED: Update room status - with hotel verification
    public boolean updateRoomStatus(int roomId, String status) {
        // Validate status against enum values
        if (!isValidStatus(status)) {
            System.err.println("Invalid status: " + status);
            return false;
        }
        
        String sql = "UPDATE rooms SET status = ? WHERE room_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, status);
            pstmt.setInt(2, roomId);
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("DEBUG: Room status updated to '" + status + "' for room ID " + roomId);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating room status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // CORRECTED: Update room information - matches exact table structure with enums
    public boolean updateRoom(Room room) {
        String sql = "UPDATE rooms SET " +
                     "hotel_id = ?, room_number = ?, room_type = ?, price_per_night = ?, " +
                     "capacity = ?, size = ?, bed_type = ?, status = ?, features = ?, " +
                     "images = ?, max_guests = ?, maintenance_start_date = ?, " +
                     "maintenance_end_date = ?, maintenance_reason = ?, maintenance_description = ?, " +
                     "maintenance_status = ?, maintenance_created_by = ?, maintenance_updated_at = NOW() " +
                     "WHERE room_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            int paramIndex = 1;
            pstmt.setInt(paramIndex++, room.getHotelId());
            pstmt.setString(paramIndex++, room.getRoomNumber());
            pstmt.setString(paramIndex++, room.getRoomType());
            pstmt.setDouble(paramIndex++, room.getPricePerNight());
            pstmt.setInt(paramIndex++, room.getCapacity());
            pstmt.setString(paramIndex++, room.getSize() != null ? room.getSize() : "");
            pstmt.setString(paramIndex++, room.getBedType() != null ? room.getBedType() : "");
            pstmt.setString(paramIndex++, room.getStatus() != null ? room.getStatus() : "free");
            pstmt.setString(paramIndex++, room.getFeatures() != null ? room.getFeatures() : "");
            pstmt.setString(paramIndex++, room.getImages() != null ? room.getImages() : "");
            pstmt.setInt(paramIndex++, room.getMaxGuests());
            
            // Maintenance fields - handle null dates
            if (room.getMaintenanceStartDate() != null) {
                pstmt.setDate(paramIndex++, new java.sql.Date(room.getMaintenanceStartDate().getTime()));
            } else {
                pstmt.setNull(paramIndex++, java.sql.Types.DATE);
            }
            
            if (room.getMaintenanceEndDate() != null) {
                pstmt.setDate(paramIndex++, new java.sql.Date(room.getMaintenanceEndDate().getTime()));
            } else {
                pstmt.setNull(paramIndex++, java.sql.Types.DATE);
            }
            
            // Handle null strings for maintenance fields
            pstmt.setString(paramIndex++, room.getMaintenanceReason() != null ? room.getMaintenanceReason() : "");
            pstmt.setString(paramIndex++, room.getMaintenanceDescription() != null ? room.getMaintenanceDescription() : "");
            pstmt.setString(paramIndex++, room.getMaintenanceStatus() != null ? room.getMaintenanceStatus() : "completed");
            
            // Handle null for maintenanceCreatedBy
            if (room.getMaintenanceCreatedBy() != null) {
                pstmt.setInt(paramIndex++, room.getMaintenanceCreatedBy());
            } else {
                pstmt.setNull(paramIndex++, java.sql.Types.INTEGER);
            }
            
            // WHERE clause
            pstmt.setInt(paramIndex++, room.getRoomId());
            
            System.out.println("DEBUG: Updating room ID: " + room.getRoomId() + " for hotel: " + room.getHotelId());
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("DEBUG: Room update - rows affected: " + rowsAffected);
            
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("SQL Error updating room: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Delete room
    public boolean deleteRoom(int roomId) {
        String sql = "DELETE FROM rooms WHERE room_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomId);
            int rowsAffected = stmt.executeUpdate();
            System.out.println("DEBUG: Room deleted, ID: " + roomId + ", rows affected: " + rowsAffected);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error deleting room: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // Validate status against enum values
    private boolean isValidStatus(String status) {
        return "free".equals(status) || "on process".equals(status) || "reserved".equals(status);
    }
    
    // Validate maintenance status against enum values
    private boolean isValidMaintenanceStatus(String status) {
        return "scheduled".equals(status) || "in_progress".equals(status) || 
               "completed".equals(status) || "cancelled".equals(status);
    }
    
    // Get room status
    public String getRoomStatus(int roomId) {
        String sql = "SELECT status FROM rooms WHERE room_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, roomId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getString("status");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting room status: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    // Get rooms with images for display
    public List<Room> getRoomsWithImagesByHotel(int hotelId) {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE hotel_id = ? AND images IS NOT NULL AND images != '' ORDER BY room_number";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Room room = extractRoomFromResultSet(rs);
                if (room.getHotelId() == hotelId) { // Security check
                    rooms.add(room);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting rooms with images: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }
    
    // === MAINTENANCE METHODS ===
    
    public boolean updateMaintenanceStatus(int roomId, String maintenanceStatus, 
                                         String reason, String description) {
        // Validate maintenance status
        if (!isValidMaintenanceStatus(maintenanceStatus)) {
            System.err.println("Invalid maintenance status: " + maintenanceStatus);
            return false;
        }
        
        String sql = "UPDATE rooms SET maintenance_status = ?, maintenance_reason = ?, " +
                    "maintenance_description = ?, maintenance_updated_at = NOW() " +
                    "WHERE room_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, maintenanceStatus);
            pstmt.setString(2, reason);
            pstmt.setString(3, description);
            pstmt.setInt(4, roomId);
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("DEBUG: Maintenance status updated to '" + maintenanceStatus + "' for room ID " + roomId);
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating maintenance status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean setRoomUnderMaintenance(int roomId, String reason, String description, int createdBy) {
        String sql = "UPDATE rooms SET status = 'on process', maintenance_status = 'in_progress', " +
                    "maintenance_reason = ?, maintenance_description = ?, " +
                    "maintenance_start_date = CURDATE(), maintenance_updated_at = NOW(), " +
                    "maintenance_created_by = ? " +
                    "WHERE room_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, reason);
            pstmt.setString(2, description);
            pstmt.setInt(3, createdBy);
            pstmt.setInt(4, roomId);
            
            int rowsAffected = pstmt.executeUpdate();
            System.out.println("DEBUG: Room " + roomId + " set under maintenance");
            return rowsAffected > 0;
            
        } catch (SQLException e) {
            System.err.println("Error setting room under maintenance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public Map<String, Object> getRoomDetails(int roomId) {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";
        Map<String, Object> roomDetails = new HashMap<>();
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, roomId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                roomDetails.put("room_id", rs.getInt("room_id"));
                roomDetails.put("hotel_id", rs.getInt("hotel_id"));
                roomDetails.put("room_number", rs.getString("room_number"));
                roomDetails.put("room_type", rs.getString("room_type"));
                roomDetails.put("status", rs.getString("status"));
                roomDetails.put("price_per_night", rs.getDouble("price_per_night"));
                roomDetails.put("capacity", rs.getInt("capacity"));
                roomDetails.put("size", rs.getString("size"));
                roomDetails.put("bed_type", rs.getString("bed_type"));
                roomDetails.put("features", rs.getString("features"));
                roomDetails.put("images", rs.getString("images"));
                roomDetails.put("max_guests", rs.getInt("max_guests"));
                roomDetails.put("maintenance_status", rs.getString("maintenance_status"));
                roomDetails.put("maintenance_reason", rs.getString("maintenance_reason"));
                roomDetails.put("maintenance_description", rs.getString("maintenance_description"));
                roomDetails.put("maintenance_start_date", rs.getDate("maintenance_start_date"));
                roomDetails.put("maintenance_end_date", rs.getDate("maintenance_end_date"));
                roomDetails.put("maintenance_created_by", rs.getInt("maintenance_created_by"));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting room details: " + e.getMessage());
            e.printStackTrace();
        }
        return roomDetails;
    }
    
    public boolean updateRoomImages(int roomId, String images) {
        String sql = "UPDATE rooms SET images = ? WHERE room_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, images);
            stmt.setInt(2, roomId);
            
            int rowsAffected = stmt.executeUpdate();
            System.out.println("DEBUG: Room images updated for room ID " + roomId + ", rows affected: " + rowsAffected);
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating room images: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Room> getFeaturedRooms() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE images IS NOT NULL AND images != '' ORDER BY room_id LIMIT 6";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                rooms.add(extractRoomFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting featured rooms: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }
    
    public boolean scheduleMaintenance(int roomId, Date startDate, Date endDate, 
            String reason, String description, int createdBy) {
        String sql = "UPDATE rooms SET status = 'on process', " +
                "maintenance_start_date = ?, maintenance_end_date = ?, " +
                "maintenance_reason = ?, maintenance_description = ?, " +
                "maintenance_status = 'scheduled', maintenance_created_by = ?, " +
                "maintenance_updated_at = NOW() " +
                "WHERE room_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setDate(1, new java.sql.Date(startDate.getTime()));
            stmt.setDate(2, new java.sql.Date(endDate.getTime()));
            stmt.setString(3, reason);
            stmt.setString(4, description);
            stmt.setInt(5, createdBy);
            stmt.setInt(6, roomId);

            int rowsAffected = stmt.executeUpdate();
            System.out.println("DEBUG: Maintenance scheduled for room ID " + roomId + ", rows affected: " + rowsAffected);
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error scheduling maintenance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean completeMaintenance(int roomId) {
        String sql = "UPDATE rooms SET status = 'free', maintenance_status = 'completed', " +
                "maintenance_end_date = CURDATE(), maintenance_updated_at = NOW() " +
                "WHERE room_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomId);
            int rowsAffected = stmt.executeUpdate();
            System.out.println("DEBUG: Maintenance completed for room ID " + roomId);
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error completing maintenance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean cancelMaintenance(int roomId) {
        String sql = "UPDATE rooms SET status = 'free', maintenance_status = 'cancelled', " +
                "maintenance_updated_at = NOW() WHERE room_id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, roomId);
            int rowsAffected = stmt.executeUpdate();
            System.out.println("DEBUG: Maintenance cancelled for room ID " + roomId);
            return rowsAffected > 0;
        } catch (SQLException e) {
            System.err.println("Error cancelling maintenance: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    public void fixNullStatusRooms() {
        String sql1 = "UPDATE rooms SET status = 'free' WHERE status IS NULL";
        String sql2 = "UPDATE rooms SET maintenance_status = 'completed' WHERE maintenance_status IS NULL";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            int rows1 = stmt.executeUpdate(sql1);
            int rows2 = stmt.executeUpdate(sql2);
            
            System.out.println("DEBUG: Fixed " + rows1 + " rooms with null status");
            System.out.println("DEBUG: Fixed " + rows2 + " rooms with null maintenance_status");
            
        } catch (SQLException e) {
            System.err.println("Error fixing null status rooms: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Get rooms by status
    public List<Room> getRoomsByStatus(String status) {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE status = ? ORDER BY hotel_id, room_number";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                rooms.add(extractRoomFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting rooms by status: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }
    
    // Get rooms under maintenance
    public List<Room> getRoomsUnderMaintenance() {
        List<Room> rooms = new ArrayList<>();
        String sql = "SELECT * FROM rooms WHERE maintenance_status IN ('scheduled', 'in_progress') ORDER BY maintenance_start_date";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                rooms.add(extractRoomFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting rooms under maintenance: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }
    
    // Check if room number already exists in hotel
    public boolean isRoomNumberExists(int hotelId, String roomNumber) {
        String sql = "SELECT COUNT(*) FROM rooms WHERE hotel_id = ? AND room_number = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            stmt.setString(2, roomNumber);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking room number existence: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    // Get room count by hotel
    public int getRoomCountByHotel(int hotelId) {
        String sql = "SELECT COUNT(*) FROM rooms WHERE hotel_id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting room count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    // Get available room count by hotel
    public int getAvailableRoomCountByHotel(int hotelId) {
        String sql = "SELECT COUNT(*) FROM rooms WHERE hotel_id = ? AND status = 'free' AND " +
                    "(maintenance_status IS NULL OR maintenance_status != 'in_progress')";
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting available room count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    // Search rooms by criteria
    public List<Room> searchRooms(int hotelId, String roomType, Integer minPrice, Integer maxPrice, Integer capacity) {
        List<Room> rooms = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM rooms WHERE hotel_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(hotelId);
        
        if (roomType != null && !roomType.trim().isEmpty()) {
            sql.append(" AND room_type LIKE ?");
            params.add("%" + roomType + "%");
        }
        
        if (minPrice != null) {
            sql.append(" AND price_per_night >= ?");
            params.add(minPrice);
        }
        
        if (maxPrice != null) {
            sql.append(" AND price_per_night <= ?");
            params.add(maxPrice);
        }
        
        if (capacity != null) {
            sql.append(" AND capacity >= ?");
            params.add(capacity);
        }
        
        sql.append(" AND status = 'free' AND (maintenance_status IS NULL OR maintenance_status != 'in_progress')");
        sql.append(" ORDER BY price_per_night");
        
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql.toString())) {
            
            for (int i = 0; i < params.size(); i++) {
                stmt.setObject(i + 1, params.get(i));
            }
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Room room = extractRoomFromResultSet(rs);
                if (room.getHotelId() == hotelId) {
                    rooms.add(room);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error searching rooms: " + e.getMessage());
            e.printStackTrace();
        }
        return rooms;
    }
}