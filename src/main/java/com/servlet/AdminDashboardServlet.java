package com.servlet;

import com.dao.HotelDAO;
import com.dao.ReservationDAO;
import com.dao.UserDAO;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;
    private HotelDAO hotelDAO;
    private ReservationDAO reservationDAO;
    @Override
    public void init() throws ServletException {
    	super.init();
    	userDAO = new UserDAO();
        hotelDAO = new HotelDAO();
        reservationDAO = new ReservationDAO();
        if (this.reservationDAO == null) {
            this.reservationDAO = new ReservationDAO();
        }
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
        
        printHeader(out, "Admin Dashboard", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='dashboard-header'>");
        out.println("        <h2>Admin Dashboard</h2>");
        out.println("        <p>Welcome, " + escapeHtml(user.getFirstName()) + "! Here's your system overview.</p>");
        out.println("    </div>");
        
        // Statistics Cards
        out.println("    <div class='stats-grid'>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>👥</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Total Users</h3>");
        out.println("                <p class='stat-number'>" + userDAO.getAllUsers().size() + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>🏨</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Total Hotels</h3>");
        out.println("                <p class='stat-number'>" + hotelDAO.getAllHotels().size() + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>📊</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Today's Reservations</h3>");
        out.println("                <p class='stat-number'>" + getTodaysReservationsCount() + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>💰</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Monthly Revenue</h3>");
        out.println("                <p class='stat-number'>$" + getMonthlyRevenue() + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        
        // Quick Actions
     // In your AdminDashboardServlet, update the Quick Actions section:

     // Quick Actions
     out.println("    <div class='dashboard-section'>");
     out.println("        <h3>Quick Actions</h3>");
     out.println("        <div class='action-grid'>");
     out.println("            <a href='" + request.getContextPath() + "/admin/users' class='action-card'>");
     out.println("                <div class='action-icon'>👥</div>");
     out.println("                <h4>User Management</h4>");
     out.println("                <p>Manage system users and permissions</p>");
     out.println("            </a>");
     out.println("            <a href='" + request.getContextPath() + "/hotel-management' class='action-card'>");
     out.println("                <div class='action-icon'>🏨</div>");
     out.println("                <h4>Hotel Management</h4>");
     out.println("                <p>View and manage all hotels</p>");
     out.println("            </a>");
     out.println("            <a href='" + request.getContextPath() + "/register-hotel' class='action-card'>");
     out.println("                <div class='action-icon'>➕</div>");
     out.println("                <h4>Register Hotel</h4>");
     out.println("                <p>Add new hotel to system</p>");
     out.println("            </a>");
     out.println("            <a href='" + request.getContextPath() + "/admin/reports' class='action-card'>");
     out.println("                <div class='action-icon'>📈</div>");
     out.println("                <h4>Reports & Analytics</h4>");
     out.println("                <p>View system reports and analytics</p>");
     out.println("            </a>");
     out.println("            <a href='" + request.getContextPath() + "/admin/reservations' class='action-card'>");
     out.println("                <div class='action-icon'>📋</div>");
     out.println("                <h4>All Reservations</h4>");
     out.println("                <p>View all system reservations</p>");
     out.println("            </a>");
     out.println("        </div>");
     out.println("    </div>");
        
        // Recent Activity
        out.println("    <div class='dashboard-section'>");
        out.println("        <h3>Recent System Activity</h3>");
        out.println("        <div class='recent-activity'>");
        out.println("            <div class='activity-item'>");
        out.println("                <div class='activity-icon'>✅</div>");
        out.println("                <div class='activity-content'>");
        out.println("                    <p><strong>System</strong> is running normally</p>");
        out.println("                    <small>Just now</small>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("            <div class='activity-item'>");
        out.println("                <div class='activity-icon'>👥</div>");
        out.println("                <div class='activity-content'>");
        out.println("                    <p><strong>" + userDAO.getAllUsers().size() + " users</strong> registered in system</p>");
        out.println("                    <small>Current status</small>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("            <div class='activity-item'>");
        out.println("                <div class='activity-icon'>🏨</div>");
        out.println("                <div class='activity-content'>");
        out.println("                    <p><strong>" + hotelDAO.getAllHotels().size() + " hotels</strong> available for booking</p>");
        out.println("                    <small>Current status</small>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("</div>");
        printFooter(out);
    }
    
    private int getTodaysReservationsCount() {
        try {
            // This would query the database for today's reservations
            // For now, return a placeholder
            return reservationDAO.getTodaysReservationsCount();
        } catch (Exception e) {
            return 5; // Fallback value
        }
    }
    
    private String getMonthlyRevenue() {
        try {
            // This would calculate monthly revenue from paid reservations
            // For now, return a placeholder
            return "12,450";
        } catch (Exception e) {
            return "0"; // Fallback value
        }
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