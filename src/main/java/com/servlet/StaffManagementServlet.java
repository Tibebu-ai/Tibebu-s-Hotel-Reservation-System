package com.servlet;

import com.dao.ReservationDAO;
import com.dao.RoomDAO;
import com.model.Reservation;
import com.model.Room;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/staff/reservations")
public class StaffManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private ReservationDAO reservationDAO;
    private RoomDAO roomDAO;
    
    @Override
    public void init() throws ServletException {
        super.init();
        reservationDAO = new ReservationDAO();
        roomDAO = new RoomDAO();
        if (this.reservationDAO == null) {
            this.reservationDAO = new ReservationDAO();
        }
    }
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        User user = (User) session.getAttribute("user");
        if (user == null || !isStaffUser(user)) {
            response.sendRedirect("../login");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("checkin".equals(action)) {
            checkInReservation(out, request, response, session, user);
        } else if ("checkout".equals(action)) {
            checkOutReservation(out, request, response, session, user);
        } else if ("view".equals(action)) {
            viewReservationDetails(out, request, response, session, user);
        } else {
            listStaffReservations(out, request, response, session, user);
        }
    }
    
    private boolean isStaffUser(User user) {
        return "hotel_manager".equals(user.getUserType()) || 
               "receptionist".equals(user.getUserType()) ||
               "admin".equals(user.getUserType());
    }
    
    private void listStaffReservations(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                     HttpSession session, User user) throws IOException {
    	
    	printHeader(out, "Staff - Reservation Management", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='staff-header'>");
        out.println("        <h2>Reservation Management</h2>");
        out.println("        <p>Welcome, " + user.getFirstName() + "! Manage reservations for your hotel.</p>");
        out.println("    </div>");
        
        // Check if user has a hotel assigned
        if (user.getHotelId() == null) {
            printHeader(out, "No Hotel Assigned", session);
            out.println("<div class='content-container'>");
            out.println("    <div class='error-message'>");
            out.println("        <h2><i class='fas fa-exclamation-triangle'></i> No Hotel Assignment</h2>");
            out.println("        <p>Your account (<strong>" + user.getFirstName() + " " + user.getLastName() + "</strong>) is not assigned to any hotel.</p>");
            out.println("        <p><strong>User Type:</strong> " + user.getUserType() + "</p>");
            out.println("        <p><strong>Username:</strong> " + user.getUsername() + "</p>");
            out.println("        <p>Please contact the system administrator to get assigned to a hotel.</p>");
            out.println("        <a href='../home' class='btn btn-primary'>Return to Home</a>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            return;
        }
        debugUserInfo(user);
        // Get reservations only for staff's hotel
        List<Reservation> reservations = getReservationsForStaff(user);
        
        out.println("    <div class='staff-actions'>");
        out.println("        <div class='action-buttons'>");
        out.println("            <a href='../rooms' class='btn'>View Rooms</a>");
        out.println("            <a href='maintenance' class='btn'>Room Maintenance</a>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='reservations-list'>");
        out.println("    <table class='data-table'>");
        out.println("        <thead>");
        out.println("            <tr>");
        out.println("                <th>Reservation Code</th>");
        out.println("                <th>Guest Name</th>");
        out.println("                <th>Room</th>");
        out.println("                <th>Check-in</th>");
        out.println("                <th>Check-out</th>");
        out.println("                <th>Status</th>");
        out.println("                <th>Amount</th>");
        out.println("                <th>Actions</th>");
        out.println("            </tr>");
        out.println("        </thead>");
        out.println("        <tbody>");
        
        if (reservations.isEmpty()) {
            out.println("        <tr>");
            out.println("            <td colspan='8' style='text-align: center; padding: 2rem;'>");
            out.println("                <p>No reservations found for your hotel.</p>");
            out.println("            </td>");
            out.println("        </tr>");
        } else {
            for (Reservation reservation : reservations) {
                out.println("        <tr>");
                out.println("            <td>" + reservation.getReservationCode() + "</td>");
                out.println("            <td>" + reservation.getCustomerFirstName() + " " + reservation.getCustomerLastName() + "</td>");
                out.println("            <td>Room " + getRoomNumber(reservation.getRoomId(), user) + "</td>");
                out.println("            <td>" + reservation.getCheckInDate() + "</td>");
                out.println("            <td>" + reservation.getCheckOutDate() + "</td>");
                out.println("            <td><span class='status-" + reservation.getStatus() + "'>" + reservation.getStatus() + "</span></td>");
                out.println("            <td>$" + reservation.getFinalAmount() + "</td>");
                out.println("            <td>");
                out.println("                <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn-small'>View</a>");
                if ("confirmed".equals(reservation.getStatus()) || "reserved".equals(reservation.getStatus())) {
                    out.println("                <a href='reservations?action=checkin&id=" + reservation.getReservationId() + "' class='btn-small btn-success'>Check-in</a>");
                }
                if ("checked_in".equals(reservation.getStatus())) {
                    out.println("                <a href='reservations?action=checkout&id=" + reservation.getReservationId() + "' class='btn-small btn-warning'>Check-out</a>");
                }
                out.println("            </td>");
                out.println("        </tr>");
            }
        }
        
        out.println("        </tbody>");
        out.println("    </table>");
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void viewReservationDetails(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                      HttpSession session, User user) throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect("reservations");
            return;
        }
        
        try {
            int reservationId = Integer.parseInt(idParam);
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            
            if (reservation == null) {
                response.sendRedirect("reservations");
                return;
            }
            
            // SECURITY CHECK: Verify the reservation belongs to staff's hotel
            if (user.getHotelId() == null) {
                out.println("<div class='error'>No hotel assigned to your account. Please contact administrator.</div>");
                return;
            }
            
            if (reservation.getHotelId() != user.getHotelId()) {
                out.println("<div class='error'>Unauthorized: This reservation does not belong to your hotel.</div>");
                return;
            }
            
            printHeader(out, "Reservation Details", session);
            out.println("<div class='content-container'>");
            out.println("    <h2>Reservation Details</h2>");
            out.println("    <div class='reservation-details staff-view'>");
            
            out.println("        <div class='detail-section'>");
            out.println("            <h3>Guest Information</h3>");
            out.println("            <div class='detail-grid'>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Name:</label>");
            out.println("                    <span>" + escapeHtml(reservation.getCustomerFirstName() + " " + reservation.getCustomerLastName()) + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Phone:</label>");
            out.println("                    <span>" + escapeHtml(reservation.getCustomerPhone()) + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Email:</label>");
            out.println("                    <span>" + escapeHtml(reservation.getCustomerEmail()) + "</span>");
            out.println("                </div>");
            out.println("            </div>");
            out.println("        </div>");
            
            out.println("        <div class='detail-section'>");
            out.println("            <h3>Stay Information</h3>");
            out.println("            <div class='detail-grid'>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Room:</label>");
            out.println("                    <span>Room " + getRoomNumber(reservation.getRoomId(), user) + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Check-in:</label>");
            out.println("                    <span>" + reservation.getCheckInDate() + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Check-out:</label>");
            out.println("                    <span>" + reservation.getCheckOutDate() + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Guests:</label>");
            out.println("                    <span>" + reservation.getNumberOfGuests() + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Nights:</label>");
            out.println("                    <span>" + reservation.getNumberOfNights() + "</span>");
            out.println("                </div>");
            out.println("            </div>");
            out.println("        </div>");
            
            out.println("        <div class='detail-section'>");
            out.println("            <h3>Payment Information</h3>");
            out.println("            <div class='detail-grid'>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Total Amount:</label>");
            out.println("                    <span>$" + String.format("%.2f", reservation.getTotalAmount()) + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Final Amount:</label>");
            out.println("                    <span>$" + String.format("%.2f", reservation.getFinalAmount()) + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Payment Status:</label>");
            out.println("                    <span class='status-" + reservation.getPaymentStatus() + "'>" + reservation.getPaymentStatus() + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Payment Method:</label>");
            out.println("                    <span>" + (reservation.getPaymentMethod() != null ? escapeHtml(reservation.getPaymentMethod()) : "Not paid") + "</span>");
            out.println("                </div>");
            out.println("            </div>");
            out.println("        </div>");
            
            if (reservation.getSpecialRequests() != null && !reservation.getSpecialRequests().isEmpty()) {
                out.println("        <div class='detail-section'>");
                out.println("            <h3>Special Requests</h3>");
                out.println("            <p>" + escapeHtml(reservation.getSpecialRequests()) + "</p>");
                out.println("        </div>");
            }
            
            out.println("        <div class='staff-actions'>");
            out.println("            <a href='reservations' class='btn btn-secondary'>Back to List</a>");
            if ("confirmed".equals(reservation.getStatus()) || "reserved".equals(reservation.getStatus())) {
                out.println("            <a href='reservations?action=checkin&id=" + reservation.getReservationId() + "' class='btn btn-success'>Check-in Guest</a>");
            }
            if ("checked_in".equals(reservation.getStatus())) {
                out.println("            <a href='reservations?action=checkout&id=" + reservation.getReservationId() + "' class='btn btn-warning'>Check-out Guest</a>");
            }
            out.println("        </div>");
            
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            response.sendRedirect("reservations");
        }
    }
    
    private void checkInReservation(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                   HttpSession session, User user) throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect("reservations");
            return;
        }
        
        try {
            int reservationId = Integer.parseInt(idParam);
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            
            // SECURITY CHECK: Verify the reservation belongs to staff's hotel
            if (reservation == null || user.getHotelId() == null || reservation.getHotelId() != user.getHotelId()) {
                printHeader(out, "Check-in Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error'>");
                out.println("        <h2>Check-in Failed</h2>");
                out.println("        <p>Unauthorized: You cannot check-in reservations from other hotels.</p>");
                out.println("        <a href='reservations' class='btn'>Back to Reservations</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            if (reservation != null) {
                // Update reservation status to checked_in
                reservation.setStatus("checked_in");
                boolean success = reservationDAO.updateReservationStatus(reservation);
                
                if (success) {
                    response.sendRedirect("reservations?action=view&id=" + reservationId);
                    return;
                }
            }
            
            // If failed, show error
            printHeader(out, "Check-in Failed", session);
            out.println("<div class='content-container'>");
            out.println("    <div class='error'>");
            out.println("        <h2>Check-in Failed</h2>");
            out.println("        <p>Sorry, there was an error processing the check-in.</p>");
            out.println("        <a href='reservations' class='btn'>Back to Reservations</a>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            response.sendRedirect("reservations");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("reservations");
        }
    }
    
    private void checkOutReservation(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                    HttpSession session, User user) throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect("reservations");
            return;
        }
        
        try {
            int reservationId = Integer.parseInt(idParam);
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            
            // SECURITY CHECK: Verify the reservation belongs to staff's hotel
            if (reservation == null || user.getHotelId() == null || reservation.getHotelId() != user.getHotelId()) {
                printHeader(out, "Check-out Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error'>");
                out.println("        <h2>Check-out Failed</h2>");
                out.println("        <p>Unauthorized: You cannot check-out reservations from other hotels.</p>");
                out.println("        <a href='reservations' class='btn'>Back to Reservations</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            if (reservation != null) {
                // Update reservation status to checked_out and free the room
                reservation.setStatus("checked_out");
                boolean success = reservationDAO.updateReservationStatus(reservation);
                
                if (success) {
                    // Free up the room - FIXED: Use roomId instead of roomNumber
                    Room room = roomDAO.getRoomById(reservation.getRoomId());
                    if (room != null && room.getHotelId() == user.getHotelId()) {
                        roomDAO.updateRoomStatus(room.getRoomId(), "free");
                    }
                    response.sendRedirect("reservations?action=view&id=" + reservationId);
                    return;
                }
            }
            
            // If failed, show error
            printHeader(out, "Check-out Failed", session);
            out.println("<div class='content-container'>");
            out.println("    <div class='error'>");
            out.println("        <h2>Check-out Failed</h2>");
            out.println("        <p>Sorry, there was an error processing the check-out.</p>");
            out.println("        <a href='reservations' class='btn'>Back to Reservations</a>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            response.sendRedirect("reservations");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("reservations");
        }
    }
    
    // Helper methods with hotel isolation
 // In StaffManagementServlet - replace the existing method
    private List<Reservation> getReservationsForStaff(User user) {
        // Check if user has a hotel assigned
        if (user.getHotelId() == null) {
            System.err.println("SECURITY ERROR: User " + user.getUserId() + " (" + user.getUserType() + 
                              ") has no hotel assigned but accessed staff reservations!");
            return java.util.Collections.emptyList();
        }
        
        System.out.println("DEBUG: Getting reservations for hotel ID: " + user.getHotelId() + 
                          " (User: " + user.getFirstName() + " " + user.getLastName() + ")");
        
        List<Reservation> reservations = reservationDAO.getReservationsByHotel(user.getHotelId());
        
        // Additional security: Verify each reservation belongs to the user's hotel
        List<Reservation> validReservations = new ArrayList<>();
        for (Reservation reservation : reservations) {
            if (reservation.getHotelId() == user.getHotelId()) {
                validReservations.add(reservation);
            } else {
                System.err.println("SECURITY WARNING: Reservation " + reservation.getReservationId() + 
                                 " has hotel ID " + reservation.getHotelId() + 
                                 " but user's hotel ID is " + user.getHotelId());
            }
        }
        
        return validReservations;
    }
    
    private String getRoomNumber(int roomId, User user) {
        Room room = roomDAO.getRoomById(roomId);
        if (room != null) {
            // Verify the room belongs to the staff's hotel
            if (user.getHotelId() != null && room.getHotelId() == user.getHotelId()) {
                return room.getRoomNumber();
            } else {
                System.err.println("SECURITY WARNING: User " + user.getUserId() + " tried to access room from different hotel");
                return "Unauthorized";
            }
        }
        return "Unknown";
    }
    
    // Override the getRoomNumber method without user parameter for backward compatibility
    private String getRoomNumber(int roomId) {
        Room room = roomDAO.getRoomById(roomId);
        return room != null ? room.getRoomNumber() : "Unknown";
    }
    private void debugUserInfo(User user) {
        System.out.println("=== DEBUG USER INFO ===");
        System.out.println("User ID: " + user.getUserId());
        System.out.println("User Type: " + user.getUserType());
        System.out.println("Hotel ID: " + user.getHotelId());
        System.out.println("Username: " + user.getUsername());
        System.out.println("Name: " + user.getFirstName() + " " + user.getLastName());
        
        // Check if hotel exists
        if (user.getHotelId() != null) {
            try {
                com.dao.HotelDAO hotelDAO = new com.dao.HotelDAO();
                com.model.Hotel hotel = hotelDAO.getHotelById(user.getHotelId());
                System.out.println("Assigned Hotel: " + (hotel != null ? hotel.getHotelName() : "NOT FOUND"));
            } catch (Exception e) {
                System.err.println("Error checking hotel: " + e.getMessage());
            }
        } else {
            System.err.println("WARNING: User has no hotel assigned!");
        }
        System.out.println("=== END DEBUG ===");
    }
}