package com.servlet;

import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/home")
public class HomeServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("login");
            return;
        }
        
        // Redirect admin to admin dashboard
        if ("admin".equals(user.getUserType())) {
            response.sendRedirect("admin/dashboard");
            return;
        }
        
        printHeader(out, "Home", session);
        out.println("<div class='welcome-container'>");
        out.println("    <h2>Welcome, " + escapeHtml(user.getFirstName()) + " " + escapeHtml(user.getLastName()) + "!</h2>");
        out.println("    <p>User Type: " + escapeHtml(user.getUserType()) + "</p>");
        
        // Show assigned hotel info for staff users
        if (("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType())) && user.getHotelId() != null) {
            out.println("    <div class='assigned-hotel-info'>");
            out.println("        <p><strong>Assigned Hotel ID:</strong> " + user.getHotelId() + "</p>");
            out.println("    </div>");
        }
        
        out.println("    <div class='dashboard'>");
        out.println("        <h3>Quick Actions</h3>");
        out.println("        <div class='action-buttons'>");
        
        // Show appropriate actions based on user type
        if ("customer".equals(user.getUserType())) {
            // Customer actions
            out.println("            <a href='hotels' class='btn btn-primary'>View Hotels</a>");
            out.println("            <a href='reservations' class='btn btn-secondary'>My Reservations</a>");
            out.println("            <a href='profile' class='btn btn-info'>My Profile</a>");
            
        } else if ("hotel_manager".equals(user.getUserType())) {
            // Hotel Manager actions - restricted to their hotel
            if (user.getHotelId() != null) {
                out.println("            <a href='hotels?action=view&id=" + user.getHotelId() + "' class='btn btn-primary'>My Hotel</a>");
                out.println("            <a href='admin/rooms?hotelId=" + user.getHotelId() + "' class='btn btn-warning'>Manage Rooms</a>");
                out.println("            <a href='reservations' class='btn btn-secondary'>Hotel Reservations</a>");
                out.println("            <a href='staff/maintenance' class='btn btn-info'>Room Maintenance</a>");
            } else {
                out.println("            <div class='error-message'>");
                out.println("                <p>No hotel assigned to your account. Please contact administrator.</p>");
                out.println("            </div>");
            }
            
        } else if ("receptionist".equals(user.getUserType())) {
            // Receptionist actions - restricted to their hotel
            if (user.getHotelId() != null) {
                out.println("            <a href='hotels?action=view&id=" + user.getHotelId() + "' class='btn btn-primary'>My Hotel</a>");
                out.println("            <a href='reservations' class='btn btn-secondary'>Manage Reservations</a>");
                out.println("            <a href='staff/checkin' class='btn btn-success'>Check-in Guests</a>");
                out.println("            <a href='staff/checkout' class='btn btn-info'>Check-out Guests</a>");
            } else {
                out.println("            <div class='error-message'>");
                out.println("                <p>No hotel assigned to your account. Please contact administrator.</p>");
                out.println("            </div>");
            }
        }
        
        out.println("        </div>");
        out.println("    </div>");
        
        // Additional role-specific information
        out.println("    <div class='role-info'>");
        if ("customer".equals(user.getUserType())) {
            out.println("        <h4>Customer Portal</h4>");
            out.println("        <p>Browse hotels, make reservations, and manage your bookings.</p>");
            
        } else if ("hotel_manager".equals(user.getUserType())) {
            out.println("        <h4>Hotel Manager Portal</h4>");
            out.println("        <p>Manage your hotel's rooms, view reservations, and handle maintenance.</p>");
            
        } else if ("receptionist".equals(user.getUserType())) {
            out.println("        <h4>Receptionist Portal</h4>");
            out.println("        <p>Handle guest check-ins, check-outs, and manage daily operations.</p>");
        }
        out.println("    </div>");
        
        out.println("</div>");
        printFooter(out);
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
}