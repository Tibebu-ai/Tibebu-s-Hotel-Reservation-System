package com.dao;

import com.model.Reservation;
import com.model.Room;
import com.util.DatabaseConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ReservationDAO {
    
    // Add these methods for the AdminDashboardServlet
    public int getTodaysReservationsCount() {
        String sql = "SELECT COUNT(*) FROM reservations WHERE DATE(created_at) = CURDATE()";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting today's reservations count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    public double getMonthlyRevenue() {
        String sql = "SELECT COALESCE(SUM(final_amount), 0) FROM reservations " +
                    "WHERE MONTH(created_at) = MONTH(CURDATE()) " +
                    "AND YEAR(created_at) = YEAR(CURDATE()) " +
                    "AND payment_status = 'paid'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting monthly revenue: " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }
    
    public List<Reservation> getAllReservations() {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                reservations.add(extractReservationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting all reservations: " + e.getMessage());
            e.printStackTrace();
        }
        return reservations;
    }
    
    // Additional useful methods for admin dashboard
    public int getTotalReservationsCount() {
        String sql = "SELECT COUNT(*) FROM reservations";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting total reservations count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    public int getPendingReservationsCount() {
        String sql = "SELECT COUNT(*) FROM reservations WHERE status = 'on process'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting pending reservations count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    public int getConfirmedReservationsCount() {
        String sql = "SELECT COUNT(*) FROM reservations WHERE status = 'reserved'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting confirmed reservations count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    public List<Reservation> getRecentReservations(int limit) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations ORDER BY created_at DESC LIMIT ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, limit);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(extractReservationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting recent reservations: " + e.getMessage());
            e.printStackTrace();
        }
        return reservations;
    }

    // FIXED: createReservation method with proper room ID handling
    public boolean createReservation(Reservation reservation) {
        System.out.println("DEBUG: Starting reservation creation...");
        
        // EXACT SQL matching your table structure
        String sql = "INSERT INTO reservations (reservation_code, user_id, customer_first_name, " +
                    "customer_last_name, customer_phone, customer_email, customer_address, hotel_id, room_id, " +
                    "check_in_date, check_out_date, number_of_guests, number_of_nights, special_requests, " +
                    "room_price, total_amount, tax_amount, discount_amount, final_amount, " +
                    "payment_method, payment_status, amount_paid, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            System.out.println("DEBUG: Database connection established");
            
            String reservationCode = generateReservationCode();
            System.out.println("DEBUG: Generated reservation code: " + reservationCode);
            
            // Set parameters in EXACT order matching SQL
            stmt.setString(1, reservationCode);
            stmt.setInt(2, reservation.getUserId());
            stmt.setString(3, reservation.getCustomerFirstName());
            stmt.setString(4, reservation.getCustomerLastName());
            stmt.setString(5, reservation.getCustomerPhone());
            stmt.setString(6, reservation.getCustomerEmail());
            stmt.setString(7, reservation.getCustomerAddress() != null ? reservation.getCustomerAddress() : "");
            stmt.setInt(8, reservation.getHotelId());
            stmt.setInt(9, reservation.getRoomId());
            stmt.setDate(10, reservation.getCheckInDate());
            stmt.setDate(11, reservation.getCheckOutDate());
            stmt.setInt(12, reservation.getNumberOfGuests());
            
            // Calculate number of nights
            long nights = 1;
            if (reservation.getCheckInDate() != null && reservation.getCheckOutDate() != null) {
                nights = (reservation.getCheckOutDate().getTime() - reservation.getCheckInDate().getTime()) / (1000 * 60 * 60 * 24);
                nights = Math.max(1, nights);
            }
            stmt.setInt(13, (int) nights);
            
            stmt.setString(14, reservation.getSpecialRequests() != null ? reservation.getSpecialRequests() : "");
            
            // Calculate prices
            RoomDAO roomDAO = new RoomDAO();
            Room room = roomDAO.getRoomById(reservation.getRoomId());
            System.out.println("DEBUG: Room retrieved: " + (room != null ? room.getRoomNumber() : "null"));
            
            double roomPrice = room != null ? room.getPricePerNight() : 0;
            double totalAmount = roomPrice * nights;
            double taxAmount = totalAmount * 0.15; // 15% tax
            double discountAmount = 0;
            double finalAmount = totalAmount + taxAmount - discountAmount;
            
            System.out.println("DEBUG: Room price: " + roomPrice + ", Nights: " + nights + ", Total: " + totalAmount);
            
            stmt.setDouble(15, roomPrice);
            stmt.setDouble(16, totalAmount);
            stmt.setDouble(17, taxAmount);
            stmt.setDouble(18, discountAmount);
            stmt.setDouble(19, finalAmount);
            stmt.setString(20, "credit_card"); // default payment method
            stmt.setString(21, "pending"); // payment_status
            stmt.setDouble(22, 0); // amount_paid starts at 0
            stmt.setString(23, "on process"); // status
            
            System.out.println("DEBUG: Executing SQL insert...");
            int affectedRows = stmt.executeUpdate();
            System.out.println("DEBUG: Insert executed, affected rows: " + affectedRows);
            
            if (affectedRows > 0) {
                // Get the generated reservation ID
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int reservationId = generatedKeys.getInt(1);
                        reservation.setReservationId(reservationId);
                        reservation.setReservationCode(reservationCode);
                        System.out.println("DEBUG: Reservation created with ID: " + reservationId);
                    }
                }
                
                // FIXED: Update room status using room ID instead of room number
                if (room != null) {
                    boolean roomUpdated = roomDAO.updateRoomStatus(reservation.getRoomId(), "on process");
                    System.out.println("DEBUG: Room status updated: " + roomUpdated);
                } else {
                    System.err.println("DEBUG: Could not update room status - room not found");
                }
                
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("DEBUG: SQL Error creating reservation: " + e.getMessage());
            System.err.println("DEBUG: SQL State: " + e.getSQLState());
            System.err.println("DEBUG: Error Code: " + e.getErrorCode());
            e.printStackTrace();
        } catch (Exception e) {
            System.err.println("DEBUG: General Error creating reservation: " + e.getMessage());
            e.printStackTrace();
        }
        
        return false;
    }
    
    public List<Reservation> getReservationsByUser(int userId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT * FROM reservations WHERE user_id = ? ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(extractReservationFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting reservations by user: " + e.getMessage());
            e.printStackTrace();
        }
        return reservations;
    }
    
    public Reservation getReservationById(int reservationId) {
        Reservation reservation = null;
        String sql = "SELECT * FROM reservations WHERE reservation_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, reservationId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                reservation = extractReservationFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error getting reservation by ID: " + e.getMessage());
            e.printStackTrace();
        }
        return reservation;
    }
    
    public boolean cancelReservation(int reservationId, String reason) {
        String sql = "UPDATE reservations SET status = 'cancelled', cancellation_reason = ?, updated_at = CURRENT_TIMESTAMP WHERE reservation_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, reason);
            stmt.setInt(2, reservationId);
            
            boolean success = stmt.executeUpdate() > 0;
            
            if (success) {
                // Free up the room
                Reservation reservation = getReservationById(reservationId);
                if (reservation != null) {
                    RoomDAO roomDAO = new RoomDAO();
                    // FIXED: Use room ID directly from reservation instead of getting room first
                    roomDAO.updateRoomStatus(reservation.getRoomId(), "free");
                    System.out.println("DEBUG: Room " + reservation.getRoomId() + " set to free after cancellation");
                }
            }
            
            return success;
        } catch (SQLException e) {
            System.err.println("Error cancelling reservation: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    // FIXED: updatePayment method with proper room ID handling
    public boolean updatePayment(Reservation reservation) {
        System.out.println("DEBUG: Starting payment update for reservation ID: " + reservation.getReservationId());
        
        // EXACT SQL matching your table structure
        String sql = "UPDATE reservations SET payment_method = ?, payment_status = ?, amount_paid = ?, " +
                    "transaction_id = ?, receipt_number = ?, receipt_path = ?, payment_notes = ?, " +
                    "payment_date = CURRENT_TIMESTAMP, status = ?, updated_at = CURRENT_TIMESTAMP " +
                    "WHERE reservation_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            // Set parameters with proper validation
            stmt.setString(1, reservation.getPaymentMethod() != null ? reservation.getPaymentMethod() : "credit_card");
            stmt.setString(2, reservation.getPaymentStatus() != null ? reservation.getPaymentStatus() : "pending");
            stmt.setDouble(3, reservation.getAmountPaid());
            stmt.setString(4, reservation.getTransactionId() != null ? reservation.getTransactionId() : "");
            stmt.setString(5, reservation.getReceiptNumber() != null ? reservation.getReceiptNumber() : "");
            stmt.setString(6, reservation.getReceiptFilePath() != null ? reservation.getReceiptFilePath() : "");
            stmt.setString(7, reservation.getPaymentNotes() != null ? reservation.getPaymentNotes() : "");
            
            // Determine correct status based on payment status
            String reservationStatus;
            if ("paid".equals(reservation.getPaymentStatus())) {
                reservationStatus = "reserved";
            } else if ("failed".equals(reservation.getPaymentStatus())) {
                reservationStatus = "on process"; // Keep as on process for failed payments
            } else {
                reservationStatus = "on process";
            }
            stmt.setString(8, reservationStatus);
            
            stmt.setInt(9, reservation.getReservationId());
            
            System.out.println("DEBUG: Executing payment update SQL...");
            int rowsAffected = stmt.executeUpdate();
            System.out.println("DEBUG: Payment update executed, rows affected: " + rowsAffected);
            
            if (rowsAffected > 0) {
                // Update room status based on payment status
                RoomDAO roomDAO = new RoomDAO();
                
                if ("paid".equals(reservation.getPaymentStatus())) {
                    // FIXED: Use room ID directly from reservation
                    boolean roomUpdated = roomDAO.updateRoomStatus(reservation.getRoomId(), "reserved");
                    System.out.println("DEBUG: Room status updated to 'reserved': " + roomUpdated);
                } else if ("failed".equals(reservation.getPaymentStatus())) {
                    // For failed payments, keep room as "on process" to allow retry
                    boolean roomUpdated = roomDAO.updateRoomStatus(reservation.getRoomId(), "on process");
                    System.out.println("DEBUG: Room status kept as 'on process' for failed payment: " + roomUpdated);
                }
                return true;
            }
            
            return false;
        } catch (SQLException e) {
            System.err.println("Error updating payment: " + e.getMessage());
            System.err.println("SQL State: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateReservationStatus(Reservation reservation) {
        String sql = "UPDATE reservations SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE reservation_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, reservation.getStatus());
            stmt.setInt(2, reservation.getReservationId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating reservation status: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    // FIXED: Enhanced method to get reservations by hotel with proper error handling
    public List<Reservation> getReservationsByHotel(int hotelId) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT r.* FROM reservations r " +
                    "JOIN rooms rm ON r.room_id = rm.room_id " +
                    "WHERE rm.hotel_id = ? ORDER BY r.created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            System.out.println("DEBUG: Executing query for hotel ID: " + hotelId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                Reservation reservation = extractReservationFromResultSet(rs);
                // Add room number for debugging
                String roomNumber = rs.getString("room_number");
                System.out.println("DEBUG: Found reservation " + reservation.getReservationId() + 
                                 " for room " + roomNumber + " in hotel " + hotelId);
                reservations.add(reservation);
            }
            
            System.out.println("DEBUG: Total reservations found for hotel " + hotelId + ": " + reservations.size());
            
        } catch (SQLException e) {
            System.err.println("Error getting reservations by hotel: " + e.getMessage());
            e.printStackTrace();
        }
        return reservations;
    }
    
    // NEW: Method to get reservations by hotel with date range
    public List<Reservation> getReservationsByHotelAndDateRange(int hotelId, Date startDate, Date endDate) {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT r.* FROM reservations r " +
                    "JOIN rooms rm ON r.room_id = rm.room_id " +
                    "WHERE rm.hotel_id = ? AND r.check_in_date >= ? AND r.check_out_date <= ? " +
                    "ORDER BY r.created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            stmt.setDate(2, startDate);
            stmt.setDate(3, endDate);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                reservations.add(extractReservationFromResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting reservations by hotel and date range: " + e.getMessage());
            e.printStackTrace();
        }
        return reservations;
    }
    
    // NEW: Method to check room availability
    public boolean isRoomAvailable(int roomId, Date checkIn, Date checkOut) {
        String sql = "SELECT COUNT(*) FROM reservations " +
                    "WHERE room_id = ? AND status IN ('on process', 'reserved', 'checked_in') " +
                    "AND ((check_in_date <= ? AND check_out_date >= ?) OR " +
                    "(check_in_date <= ? AND check_out_date >= ?) OR " +
                    "(check_in_date >= ? AND check_out_date <= ?))";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, roomId);
            stmt.setDate(2, checkOut);
            stmt.setDate(3, checkIn);
            stmt.setDate(4, checkIn);
            stmt.setDate(5, checkOut);
            stmt.setDate(6, checkIn);
            stmt.setDate(7, checkOut);
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            System.err.println("Error checking room availability: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    // NEW: Method to get active reservations count by hotel
    public int getActiveReservationsCountByHotel(int hotelId) {
        String sql = "SELECT COUNT(*) FROM reservations r " +
                    "JOIN rooms rm ON r.room_id = rm.room_id " +
                    "WHERE rm.hotel_id = ? AND r.status IN ('on process', 'reserved', 'checked_in')";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error getting active reservations count by hotel: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }
    
    // NEW: Method to get room ID by room number and hotel ID (helper method)
    public Integer getRoomIdByNumber(String roomNumber, int hotelId) {
        String sql = "SELECT room_id FROM rooms WHERE room_number = ? AND hotel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, roomNumber);
            stmt.setInt(2, hotelId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("room_id");
            }
        } catch (SQLException e) {
            System.err.println("Error getting room ID by number: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
    
    private String generateReservationCode() {
        return "RES" + System.currentTimeMillis();
    }
    
    private Reservation extractReservationFromResultSet(ResultSet rs) throws SQLException {
        Reservation reservation = new Reservation();
        reservation.setReservationId(rs.getInt("reservation_id"));
        reservation.setReservationCode(rs.getString("reservation_code"));
        reservation.setUserId(rs.getInt("user_id"));
        reservation.setCustomerFirstName(rs.getString("customer_first_name"));
        reservation.setCustomerLastName(rs.getString("customer_last_name"));
        reservation.setCustomerPhone(rs.getString("customer_phone"));
        reservation.setCustomerEmail(rs.getString("customer_email"));
        reservation.setCustomerAddress(rs.getString("customer_address"));
        reservation.setHotelId(rs.getInt("hotel_id"));
        reservation.setRoomId(rs.getInt("room_id"));
        reservation.setCheckInDate(rs.getDate("check_in_date"));
        reservation.setCheckOutDate(rs.getDate("check_out_date"));
        reservation.setNumberOfGuests(rs.getInt("number_of_guests"));
        reservation.setNumberOfNights(rs.getInt("number_of_nights"));
        reservation.setSpecialRequests(rs.getString("special_requests"));
        reservation.setRoomPrice(rs.getDouble("room_price"));
        reservation.setTotalAmount(rs.getDouble("total_amount"));
        reservation.setTaxAmount(rs.getDouble("tax_amount"));
        reservation.setDiscountAmount(rs.getDouble("discount_amount"));
        reservation.setFinalAmount(rs.getDouble("final_amount"));
        reservation.setPaymentMethod(rs.getString("payment_method"));
        reservation.setPaymentStatus(rs.getString("payment_status"));
        reservation.setAmountPaid(rs.getDouble("amount_paid"));
        reservation.setTransactionId(rs.getString("transaction_id"));
        reservation.setReceiptNumber(rs.getString("receipt_number"));
        reservation.setReceiptFilePath(rs.getString("receipt_path"));
        reservation.setPaymentNotes(rs.getString("payment_notes"));
        reservation.setStatus(rs.getString("status"));
        reservation.setCancellationReason(rs.getString("cancellation_reason"));
        reservation.setCheckedInAt(rs.getTimestamp("checked_in_at"));
        reservation.setCheckedOutAt(rs.getTimestamp("checked_out_at"));
        reservation.setCreatedAt(rs.getTimestamp("created_at"));
        reservation.setUpdatedAt(rs.getTimestamp("updated_at"));
        return reservation;
    }
}