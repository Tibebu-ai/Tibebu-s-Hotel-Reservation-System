package com.servlet;

import com.dao.ReservationDAO;
import com.dao.HotelDAO;
import com.dao.RoomDAO;
import com.model.Reservation;
import com.model.Hotel;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/admin/reservations")
public class AdminReservationsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private ReservationDAO reservationDAO;
    private HotelDAO hotelDAO;
    private RoomDAO roomDAO;
    
    public void init() throws ServletException {
        reservationDAO = new ReservationDAO();
        hotelDAO = new HotelDAO();
        roomDAO = new RoomDAO();
    }
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession(false);
        
        // Check authentication and authorization
        if (session == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        User user = (User) session.getAttribute("user");
        if (user == null || !"admin".equals(user.getUserType())) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("view".equals(action)) {
            viewReservationDetails(out, request, response, session, user);
        } else if ("update".equals(action)) {
            updateReservationStatus(out, request, response, session, user);
        } else if ("cancel".equals(action)) {
            cancelReservation(out, request, response, session, user);
        } else {
            listAllReservations(out, session, user);
        }
    }
    
    private void listAllReservations(PrintWriter out, HttpSession session, User user) {
        printHeader(out, "Admin - All Reservations", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='dashboard-header'>");
        out.println("        <h2>All Reservations</h2>");
        out.println("        <p>Manage reservations across all hotels in the system.</p>");
        out.println("    </div>");
        
        // Get all reservations
        List<Reservation> reservations = reservationDAO.getAllReservations();
        
        // Statistics Cards
        out.println("    <div class='stats-grid'>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>📋</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Total Reservations</h3>");
        out.println("                <p class='stat-number'>" + reservationDAO.getTotalReservationsCount() + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>⏳</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Pending</h3>");
        out.println("                <p class='stat-number'>" + reservationDAO.getPendingReservationsCount() + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>✅</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Confirmed</h3>");
        out.println("                <p class='stat-number'>" + reservationDAO.getConfirmedReservationsCount() + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>💰</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Monthly Revenue</h3>");
        out.println("                <p class='stat-number'>$" + String.format("%.2f", reservationDAO.getMonthlyRevenue()) + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='data-section'>");
        out.println("    <table class='data-table'>");
        out.println("        <thead>");
        out.println("            <tr>");
        out.println("                <th>Reservation Code</th>");
        out.println("                <th>Guest Name</th>");
        out.println("                <th>Hotel</th>");
        out.println("                <th>Room</th>");
        out.println("                <th>Check-in</th>");
        out.println("                <th>Check-out</th>");
        out.println("                <th>Status</th>");
        out.println("                <th>Payment</th>");
        out.println("                <th>Amount</th>");
        out.println("                <th>Actions</th>");
        out.println("            </tr>");
        out.println("        </thead>");
        out.println("        <tbody>");
        
        if (reservations.isEmpty()) {
            out.println("        <tr>");
            out.println("            <td colspan='10' style='text-align: center; padding: 2rem;'>");
            out.println("                <p>No reservations found in the system.</p>");
            out.println("            </td>");
            out.println("        </tr>");
        } else {
            for (Reservation reservation : reservations) {
                String hotelName = getHotelName(reservation.getHotelId());
                String roomNumber = getRoomNumber(reservation.getRoomId());
                
                out.println("        <tr>");
                out.println("            <td>" + escapeHtml(reservation.getReservationCode()) + "</td>");
                out.println("            <td>" + escapeHtml(reservation.getCustomerFirstName() + " " + reservation.getCustomerLastName()) + "</td>");
                out.println("            <td>" + escapeHtml(hotelName) + "</td>");
                out.println("            <td>" + escapeHtml(roomNumber) + "</td>");
                out.println("            <td>" + reservation.getCheckInDate() + "</td>");
                out.println("            <td>" + reservation.getCheckOutDate() + "</td>");
                out.println("            <td><span class='status-badge status-" + reservation.getStatus() + "'>" + reservation.getStatus() + "</span></td>");
                out.println("            <td><span class='status-badge status-" + reservation.getPaymentStatus() + "'>" + reservation.getPaymentStatus() + "</span></td>");
                out.println("            <td>$" + String.format("%.2f", reservation.getFinalAmount()) + "</td>");
                out.println("            <td class='action-buttons'>");
                out.println("                <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn-small'>View</a>");
                if ("on process".equals(reservation.getStatus()) || "confirmed".equals(reservation.getStatus())) {
                    out.println("                <a href='reservations?action=cancel&id=" + reservation.getReservationId() + "' class='btn-small btn-danger' onclick='return confirm(\"Are you sure you want to cancel this reservation?\")'>Cancel</a>");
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
            response.sendRedirect(request.getContextPath() + "/admin/reservations");
            return;
        }
        
        try {
            int reservationId = Integer.parseInt(idParam);
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            
            if (reservation == null) {
                response.sendRedirect(request.getContextPath() + "/admin/reservations");
                return;
            }
            
            String hotelName = getHotelName(reservation.getHotelId());
            String roomNumber = getRoomNumber(reservation.getRoomId());
            
            printHeader(out, "Reservation Details - " + reservation.getReservationCode(), session);
            out.println("<div class='content-container'>");
            out.println("    <div class='dashboard-header'>");
            out.println("        <h2>Reservation Details</h2>");
            out.println("        <p>Reservation Code: " + escapeHtml(reservation.getReservationCode()) + "</p>");
            out.println("    </div>");
            
            out.println("    <div class='detail-sections'>");
            
            // Guest Information
            out.println("    <div class='detail-section'>");
            out.println("        <h3>Guest Information</h3>");
            out.println("        <div class='detail-grid'>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Name:</label>");
            out.println("                <span>" + escapeHtml(reservation.getCustomerFirstName() + " " + reservation.getCustomerLastName()) + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Phone:</label>");
            out.println("                <span>" + escapeHtml(reservation.getCustomerPhone()) + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Email:</label>");
            out.println("                <span>" + escapeHtml(reservation.getCustomerEmail()) + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Address:</label>");
            out.println("                <span>" + escapeHtml(reservation.getCustomerAddress()) + "</span>");
            out.println("            </div>");
            out.println("        </div>");
            out.println("    </div>");
            
            // Stay Information
            out.println("    <div class='detail-section'>");
            out.println("        <h3>Stay Information</h3>");
            out.println("        <div class='detail-grid'>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Hotel:</label>");
            out.println("                <span>" + escapeHtml(hotelName) + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Room:</label>");
            out.println("                <span>" + escapeHtml(roomNumber) + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Check-in:</label>");
            out.println("                <span>" + reservation.getCheckInDate() + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Check-out:</label>");
            out.println("                <span>" + reservation.getCheckOutDate() + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Guests:</label>");
            out.println("                <span>" + reservation.getNumberOfGuests() + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Nights:</label>");
            out.println("                <span>" + reservation.getNumberOfNights() + "</span>");
            out.println("            </div>");
            out.println("        </div>");
            out.println("    </div>");
            
            // Payment Information
            out.println("    <div class='detail-section'>");
            out.println("        <h3>Payment Information</h3>");
            out.println("        <div class='detail-grid'>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Room Price:</label>");
            out.println("                <span>$" + String.format("%.2f", reservation.getRoomPrice()) + "/night</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Total Amount:</label>");
            out.println("                <span>$" + String.format("%.2f", reservation.getTotalAmount()) + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Tax Amount:</label>");
            out.println("                <span>$" + String.format("%.2f", reservation.getTaxAmount()) + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Final Amount:</label>");
            out.println("                <span>$" + String.format("%.2f", reservation.getFinalAmount()) + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Payment Status:</label>");
            out.println("                <span class='status-badge status-" + reservation.getPaymentStatus() + "'>" + reservation.getPaymentStatus() + "</span>");
            out.println("            </div>");
            out.println("            <div class='detail-item'>");
            out.println("                <label>Payment Method:</label>");
            out.println("                <span>" + (reservation.getPaymentMethod() != null ? escapeHtml(reservation.getPaymentMethod()) : "Not paid") + "</span>");
            out.println("            </div>");
            out.println("        </div>");
            out.println("    </div>");
            
            if (reservation.getSpecialRequests() != null && !reservation.getSpecialRequests().isEmpty()) {
                out.println("    <div class='detail-section'>");
                out.println("        <h3>Special Requests</h3>");
                out.println("        <p>" + escapeHtml(reservation.getSpecialRequests()) + "</p>");
                out.println("    </div>");
            }
            
            out.println("    </div>");
            
            // Action Buttons
            out.println("    <div class='action-buttons'>");
            out.println("        <a href='" + request.getContextPath() + "/admin/reservations' class='btn btn-secondary'>Back to List</a>");
            if ("on process".equals(reservation.getStatus()) || "confirmed".equals(reservation.getStatus())) {
                out.println("        <a href='reservations?action=cancel&id=" + reservation.getReservationId() + "' class='btn btn-danger' onclick='return confirm(\"Are you sure you want to cancel this reservation?\")'>Cancel Reservation</a>");
            }
            out.println("    </div>");
            
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin/reservations");
        }
    }
    
    private void updateReservationStatus(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                       HttpSession session, User user) throws IOException {
        // Implementation for updating reservation status
        response.sendRedirect(request.getContextPath() + "/admin/reservations");
    }
    
    private void cancelReservation(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                 HttpSession session, User user) throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/admin/reservations");
            return;
        }
        
        try {
            int reservationId = Integer.parseInt(idParam);
            String reason = "Cancelled by administrator";
            
            boolean success = reservationDAO.cancelReservation(reservationId, reason);
            
            if (success) {
                response.sendRedirect(request.getContextPath() + "/admin/reservations?action=view&id=" + reservationId);
            } else {
                response.sendRedirect(request.getContextPath() + "/admin/reservations?error=cancel_failed");
            }
            
        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/admin/reservations");
        }
    }
    
    // Helper methods
    private String getHotelName(int hotelId) {
        try {
            Hotel hotel = hotelDAO.getHotelById(hotelId);
            return hotel != null ? hotel.getHotelName() : "Unknown Hotel";
        } catch (Exception e) {
            return "Unknown Hotel";
        }
    }
    
    private String getRoomNumber(int roomId) {
        try {
            // You'll need to implement getRoomById in RoomDAO
            // For now, return a placeholder
            return "Room " + roomId;
        } catch (Exception e) {
            return "Unknown Room";
        }
    }
}