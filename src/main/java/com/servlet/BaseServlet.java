package com.servlet;

import java.io.*;
import javax.servlet.*;
import javax.servlet.http.*;

import com.model.Reservation;
import com.model.Room;
import com.model.User;
import com.dao.RoomDAO;
import com.dao.UserDAO;
import com.dao.HotelDAO;
import com.dao.ReservationDAO;

/**
 * Servlet implementation class BaseServlet
 */
public class BaseServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    protected UserDAO userDAO;
    protected RoomDAO roomDAO;
    protected ReservationDAO reservationDAO;
    protected HotelDAO hotelDAO;

    public void init() throws ServletException {
    	this.userDAO = new UserDAO();
    	roomDAO = new RoomDAO();
       reservationDAO = new ReservationDAO();
       this.hotelDAO = new HotelDAO(); // Add this
}
    
    public void printHeader(PrintWriter out, String title, HttpSession session) {
    	 if (reservationDAO == null) {
    	        reservationDAO = new ReservationDAO();
    	    }
    	    if (userDAO == null) {
    	        userDAO = new UserDAO();
    	    }
    	out.println("<!DOCTYPE html>");
        out.println("<html lang='en'>");
        out.println("<head>");
        out.println("    <meta charset='UTF-8'>");
        out.println("    <meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("    <title>" + escapeHtml(title) + " - DMC Hotel Reservation</title>");
        out.println("    <link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css'>");
        out.println("    <link rel='stylesheet' type='text/css' href='" + getServletContext().getContextPath() + "/css/styles.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("    <header>");
        out.println("        <div class='header-content'>");
        out.println("            <div class='logo'>");
        out.println("                <i class='fas fa-hotel logo-icon'></i>");
        out.println("                <h1>Debre Markos City Hotel Reservation System</h1>");
        out.println("            </div>");
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            out.println("            <div class='user-welcome'>");
            out.println("                <small>Welcome back, " + escapeHtml(user.getFirstName()) + "!</small>");
            out.println("            </div>");
        }
        out.println("        </div>");
        out.println("    </header>");
        out.println("    <nav>");
        out.println("        <ul>");
        out.println("            <li><a href='" + getServletContext().getContextPath() + "/home'><i class='fas fa-home'></i> Home</a></li>");
        
        if (session != null && session.getAttribute("user") != null) {
            User user = (User) session.getAttribute("user");
            String userType = user.getUserType();
            
            // Common menu items for all logged-in users
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/hotels'><i class='fas fa-building'></i> Hotels</a></li>");
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/reservations'><i class='fas fa-calendar-check'></i> My Reservations</a></li>");
            
            // Admin specific menu
            if ("admin".equals(userType)) {
                int pendingReservations = reservationDAO.getPendingReservationsCount();
                out.println("            <li><a href='" + getServletContext().getContextPath() + "/admin/dashboard'><i class='fas fa-tachometer-alt'></i> Dashboard</a></li>");
                out.println("            <li><a href='" + getServletContext().getContextPath() + "/admin/users'><i class='fas fa-users'></i> User Management</a></li>");
                
                // HOTEL MANAGEMENT LINKS FOR ADMIN
                out.println("            <li><a href='" + getServletContext().getContextPath() + "/hotel-management'><i class='fas fa-hotel'></i> Hotel Management</a></li>");
                out.println("            <li><a href='" + getServletContext().getContextPath() + "/register-hotel'><i class='fas fa-plus-circle'></i> Register Hotel</a></li>");
                
                out.println("            <li><a href='" + getServletContext().getContextPath() + "/admin/reports'><i class='fas fa-chart-bar'></i> Reports</a></li>");
                out.println("            <li><a href='" + getServletContext().getContextPath() + "/admin/rooms'><i class='fas fa-door-open'></i> All Rooms</a></li>");
                out.println("            <li><a href='" + getServletContext().getContextPath() + "/admin/reservations'><i class='fas fa-list-alt'></i> All Reservations");
                if (pendingReservations > 0) {
                    out.println("                <span class='notification-badge'>" + pendingReservations + "</span>");
                }
                out.println("            </a></li>");
            }

            
            // Staff specific menu
            if ("hotel_manager".equals(userType) || "receptionist".equals(userType)) {
                int hotelReservations = user.getHotelId() != null ? reservationDAO.getActiveReservationsCountByHotel(user.getHotelId()) : 0;
                out.println("            <li><a href='" + getServletContext().getContextPath() + "/staff/reservations'><i class='fas fa-concierge-bell'></i> Manage Reservations");
                if (hotelReservations > 0) {
                    out.println("                <span class='notification-badge'>" + hotelReservations + "</span>");
                }
                out.println("            </a></li>");
                out.println("            <li><a href='" + getServletContext().getContextPath() + "/staff/maintenance'><i class='fas fa-tools'></i> Room Maintenance</a></li>");
            }
            
            // Common menu items for all users
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/about'><i class='fas fa-info-circle'></i> About Us</a></li>");
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/designers'><i class='fas fa-palette'></i> Designers</a></li>");
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/contact'><i class='fas fa-envelope'></i> Contact Us</a></li>");
            
            // User menu
            out.println("            <li class='user-menu'>");
            out.println("                <i class='fas fa-user-circle'></i>");
            out.println("                <span>" + escapeHtml(user.getFirstName()) + " </span>");
            out.println("                <span class='user-badge'>" + escapeHtml(userType) + "</span>");
            out.println("                <a href='" + getServletContext().getContextPath() + "/logout'><i class='fas fa-sign-out-alt'></i> Logout</a>");
            out.println("            </li>");
        } else {
            // Menu for non-authenticated users
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/login'><i class='fas fa-sign-in-alt'></i> Login</a></li>");
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/register'><i class='fas fa-user-plus'></i> Register</a></li>");
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/about'><i class='fas fa-info-circle'></i> About Us</a></li>");
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/designers'><i class='fas fa-palette'></i> Designers</a></li>");
            out.println("            <li><a href='" + getServletContext().getContextPath() + "/contact'><i class='fas fa-envelope'></i> Contact Us</a></li>");
        }
        
        out.println("        </ul>");
        out.println("    </nav>");
        out.println("    <main>");
    }
    
    public void printFooter(PrintWriter out) {
        out.println("    </main>");
        out.println("    <footer>");
        out.println("        <div class='footer-content'>");
        out.println("            <div class='footer-links'>");
        out.println("                <a href='" + getServletContext().getContextPath() + "/terms'><i class='fas fa-file-contract'></i> Terms of Service</a>");
        out.println("                <a href='" + getServletContext().getContextPath() + "/privacy'><i class='fas fa-shield-alt'></i> Privacy Policy</a>");
        out.println("                <a href='" + getServletContext().getContextPath() + "/contact'><i class='fas fa-headset'></i> Support</a>");
        out.println("            </div>");
        out.println("            <div class='social-links'>");
        out.println("                <a href='#'><i class='fab fa-facebook'></i></a>");
        out.println("                <a href='#'><i class='fab fa-twitter'></i></a>");
        out.println("                <a href='#'><i class='fab fa-instagram'></i></a>");
        out.println("                <a href='#'><i class='fab fa-linkedin'></i></a>");
        out.println("            </div>");
        out.println("            <p>&copy; 2025 Debre Markos City Hotel Reservation System. All rights reserved.</p>");
        out.println("            <p class='footer-note'><i class='fas fa-heart'></i> Crafted with excellence for unforgettable stays</p>");
        out.println("        </div>");
        out.println("    </footer>");
        out.println("    <script src='" + getServletContext().getContextPath() + "/js/scripts.js'></script>");
        out.println("</body>");
        out.println("</html>");
    }
    
    // Security helper methods
    protected boolean canAccessHotel(User user, int hotelId) {
        if ("admin".equals(user.getUserType())) {
            return true; // Admin can access all hotels
        }
        // Staff can only access their assigned hotel
        return user.getHotelId() != null && user.getHotelId() == hotelId;
    }
    
    protected boolean canAccessRoom(User user, int roomId) {
        if ("admin".equals(user.getUserType())) {
            return true;
        }
        Room room = roomDAO.getRoomById(roomId);
        return room != null && user.getHotelId() != null && user.getHotelId() == room.getHotelId();
    }
    
    protected boolean canAccessReservation(User user, int reservationId) {
        if ("admin".equals(user.getUserType())) {
            return true;
        }
        Reservation reservation = reservationDAO.getReservationById(reservationId);
        return reservation != null && user.getHotelId() != null && 
               reservation.getHotelId() == user.getHotelId();
    }
    
    // Helper method to prevent XSS
    public String escapeHtml(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                  .replace("<", "&lt;")
                  .replace(">", "&gt;")
                  .replace("\"", "&quot;")
                  .replace("'", "&#39;");
    }
    
    // Notification methods
    protected int getUserNotificationCount(User user) {
        if (user == null) return 0;
        
        if ("admin".equals(user.getUserType())) {
            return reservationDAO.getPendingReservationsCount();
        } else if (user.getHotelId() != null && ("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType()))) {
            return reservationDAO.getActiveReservationsCountByHotel(user.getHotelId());
        }
        
        return 0;
    }
    
    // Utility methods for common UI components
    protected void printSuccessMessage(PrintWriter out, String message) {
        out.println("<div class='success-message'>");
        out.println("    <i class='fas fa-check-circle'></i>");
        out.println("    <p>" + escapeHtml(message) + "</p>");
        out.println("</div>");
    }
    
    protected void printErrorMessage(PrintWriter out, String message) {
        out.println("<div class='error-message'>");
        out.println("    <i class='fas fa-exclamation-circle'></i>");
        out.println("    <p>" + escapeHtml(message) + "</p>");
        out.println("</div>");
    }
    
    protected void printInfoMessage(PrintWriter out, String message) {
        out.println("<div class='info-message'>");
        out.println("    <i class='fas fa-info-circle'></i>");
        out.println("    <p>" + escapeHtml(message) + "</p>");
        out.println("</div>");
    }
    
    protected void printWarningMessage(PrintWriter out, String message) {
        out.println("<div class='warning-message'>");
        out.println("    <i class='fas fa-exclamation-triangle'></i>");
        out.println("    <p>" + escapeHtml(message) + "</p>");
        out.println("</div>");
    }
    
    // Common page header for content sections
    protected void printPageHeader(PrintWriter out, String title, String subtitle) {
        out.println("<div class='page-header'>");
        out.println("    <h2>" + escapeHtml(title) + "</h2>");
        if (subtitle != null && !subtitle.isEmpty()) {
            out.println("    <p>" + escapeHtml(subtitle) + "</p>");
        }
        out.println("</div>");
    }
    
    // Common action buttons
    protected void printActionButtons(PrintWriter out, String backUrl, String... actions) {
        out.println("<div class='action-buttons'>");
        if (backUrl != null) {
            out.println("    <a href='" + backUrl + "' class='btn btn-secondary'><i class='fas fa-arrow-left'></i> Back</a>");
        }
        for (int i = 0; i < actions.length; i += 2) {
            if (i + 1 < actions.length) {
                String url = actions[i];
                String label = actions[i + 1];
                String btnClass = "btn";
                if (i == 0 && backUrl == null) {
                    btnClass += " btn-primary";
                } else if (label.toLowerCase().contains("delete") || label.toLowerCase().contains("cancel")) {
                    btnClass += " btn-danger";
                } else if (label.toLowerCase().contains("edit") || label.toLowerCase().contains("update")) {
                    btnClass += " btn-warning";
                } else if (label.toLowerCase().contains("add") || label.toLowerCase().contains("create")) {
                    btnClass += " btn-success";
                }
                out.println("    <a href='" + url + "' class='" + btnClass + "'>" + escapeHtml(label) + "</a>");
            }
        }
        out.println("</div>");
    }
    
    // Loading state helper
    protected void printLoadingState(PrintWriter out) {
        out.println("<div class='loading-overlay'>");
        out.println("    <div class='spinner'></div>");
        out.println("    <p>Loading...</p>");
        out.println("</div>");
    }
}