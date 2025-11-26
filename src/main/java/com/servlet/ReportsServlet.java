package com.servlet;
import com.dao.HotelDAO;
import com.dao.ReservationDAO;
import com.dao.UserDAO;
import com.model.Hotel;
import com.model.Reservation;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/admin/reports")
public class ReportsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;
    private HotelDAO hotelDAO;
    private ReservationDAO reservationDAO;
    
    public void init() throws ServletException {
        userDAO = new UserDAO();
        hotelDAO = new HotelDAO();
        reservationDAO = new ReservationDAO();
    }
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        User user = (User) session.getAttribute("user");
        if (user == null || !"admin".equals(user.getUserType())) {
            response.sendRedirect("../login");
            return;
        }
        
        String reportType = request.getParameter("type");
        if (reportType == null) {
            reportType = "overview";
        }
        
        printHeader(out, "Reports & Analytics", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='reports-header'>");
        out.println("        <h2>Reports & Analytics</h2>");
        out.println("        <p>Comprehensive system reports and analytics</p>");
        out.println("    </div>");
        
        // Report Navigation
        out.println("    <div class='report-nav'>");
        out.println("        <a href='reports?type=overview' class='report-nav-item " + ("overview".equals(reportType) ? "active" : "") + "'>Overview</a>");
        out.println("        <a href='reports?type=reservations' class='report-nav-item " + ("reservations".equals(reportType) ? "active" : "") + "'>Reservations</a>");
        out.println("        <a href='reports?type=revenue' class='report-nav-item " + ("revenue".equals(reportType) ? "active" : "") + "'>Revenue</a>");
        out.println("        <a href='reports?type=users' class='report-nav-item " + ("users".equals(reportType) ? "active" : "") + "'>Users</a>");
        out.println("        <a href='reports?type=hotels' class='report-nav-item " + ("hotels".equals(reportType) ? "active" : "") + "'>Hotels</a>");
        out.println("    </div>");
        
        // Report Content
        out.println("    <div class='report-content'>");
        
        switch (reportType) {
            case "overview":
                showOverviewReport(out);
                break;
            case "reservations":
                showReservationsReport(out);
                break;
            case "revenue":
                showRevenueReport(out);
                break;
            case "users":
                showUsersReport(out);
                break;
            case "hotels":
                showHotelsReport(out);
                break;
            default:
                showOverviewReport(out);
        }
        
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void showOverviewReport(PrintWriter out) {
        out.println("        <h3>System Overview</h3>");
        out.println("        <div class='overview-stats'>");
        
        List<User> users = userDAO.getAllUsers();
        List<Hotel> hotels = hotelDAO.getAllHotels();
        
        out.println("            <div class='overview-stat'>");
        out.println("                <h4>Total Users</h4>");
        out.println("                <p class='stat-number'>" + users.size() + "</p>");
        out.println("                <div class='stat-breakdown'>");
        out.println("                    <span>Admins: " + countUsersByType(users, "admin") + "</span>");
        out.println("                    <span>Managers: " + countUsersByType(users, "hotel_manager") + "</span>");
        out.println("                    <span>Receptionists: " + countUsersByType(users, "receptionist") + "</span>");
        out.println("                    <span>Customers: " + countUsersByType(users, "customer") + "</span>");
        out.println("                </div>");
        out.println("            </div>");
        
        out.println("            <div class='overview-stat'>");
        out.println("                <h4>Total Hotels</h4>");
        out.println("                <p class='stat-number'>" + hotels.size() + "</p>");
        out.println("                <div class='stat-breakdown'>");
        out.println("                    <span>Active: " + hotels.size() + "</span>");
        out.println("                </div>");
        out.println("            </div>");
        
        out.println("            <div class='overview-stat'>");
        out.println("                <h4>Reservation Stats</h4>");
        out.println("                <p class='stat-number'>" + getTotalReservations() + "</p>");
        out.println("                <div class='stat-breakdown'>");
        out.println("                    <span>Pending: " + getReservationsByStatus("pending") + "</span>");
        out.println("                    <span>Confirmed: " + getReservationsByStatus("confirmed") + "</span>");
        out.println("                    <span>Checked-in: " + getReservationsByStatus("checked_in") + "</span>");
        out.println("                </div>");
        out.println("            </div>");
        
        out.println("        </div>");
    }
    
    private void showReservationsReport(PrintWriter out) {
        out.println("        <h3>Reservations Report</h3>");
        out.println("        <div class='report-table-container'>");
        out.println("            <table class='report-table'>");
        out.println("                <thead>");
        out.println("                    <tr>");
        out.println("                        <th>Reservation Code</th>");
        out.println("                        <th>Guest Name</th>");
        out.println("                        <th>Hotel</th>");
        out.println("                        <th>Check-in</th>");
        out.println("                        <th>Check-out</th>");
        out.println("                        <th>Status</th>");
        out.println("                        <th>Amount</th>");
        out.println("                    </tr>");
        out.println("                </thead>");
        out.println("                <tbody>");
        
        // This would be populated with actual reservation data
        out.println("                    <tr>");
        out.println("                        <td colspan='7' style='text-align: center; padding: 2rem;'>");
        out.println("                            <p>Reservation data will be displayed here</p>");
        out.println("                            <p><small>This feature requires additional database queries</small></p>");
        out.println("                        </td>");
        out.println("                    </tr>");
        
        out.println("                </tbody>");
        out.println("            </table>");
        out.println("        </div>");
    }
    
    private void showRevenueReport(PrintWriter out) {
        out.println("        <h3>Revenue Report</h3>");
        out.println("        <div class='revenue-stats'>");
        out.println("            <div class='revenue-card'>");
        out.println("                <h4>Total Revenue</h4>");
        out.println("                <p class='revenue-amount'>$45,670</p>");
        out.println("            </div>");
        out.println("            <div class='revenue-card'>");
        out.println("                <h4>This Month</h4>");
        out.println("                <p class='revenue-amount'>$12,450</p>");
        out.println("            </div>");
        out.println("            <div class='revenue-card'>");
        out.println("                <h4>Last Month</h4>");
        out.println("                <p class='revenue-amount'>$10,890</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='revenue-chart-placeholder'>");
        out.println("            <h4>Revenue Trend (Last 6 Months)</h4>");
        out.println("            <div class='chart-container'>");
        out.println("                <p>📈 Revenue chart visualization would appear here</p>");
        out.println("                <p><small>This would show monthly revenue trends with interactive charts</small></p>");
        out.println("            </div>");
        out.println("        </div>");
    }
    
    private void showUsersReport(PrintWriter out) {
        List<User> users = userDAO.getAllUsers();
        
        out.println("        <h3>Users Report</h3>");
        out.println("        <div class='user-stats'>");
        out.println("            <div class='user-stat'>");
        out.println("                <h4>User Distribution</h4>");
        out.println("                <div class='user-type-breakdown'>");
        out.println("                    <div class='user-type-item'>");
        out.println("                        <span class='user-type-badge admin'>Admin</span>");
        out.println("                        <span class='user-count'>" + countUsersByType(users, "admin") + "</span>");
        out.println("                    </div>");
        out.println("                    <div class='user-type-item'>");
        out.println("                        <span class='user-type-badge manager'>Manager</span>");
        out.println("                        <span class='user-count'>" + countUsersByType(users, "hotel_manager") + "</span>");
        out.println("                    </div>");
        out.println("                    <div class='user-type-item'>");
        out.println("                        <span class='user-type-badge receptionist'>Receptionist</span>");
        out.println("                        <span class='user-count'>" + countUsersByType(users, "receptionist") + "</span>");
        out.println("                    </div>");
        out.println("                    <div class='user-type-item'>");
        out.println("                        <span class='user-type-badge customer'>Customer</span>");
        out.println("                        <span class='user-count'>" + countUsersByType(users, "customer") + "</span>");
        out.println("                    </div>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='report-table-container'>");
        out.println("            <table class='report-table'>");
        out.println("                <thead>");
        out.println("                    <tr>");
        out.println("                        <th>User ID</th>");
        out.println("                        <th>Username</th>");
        out.println("                        <th>Name</th>");
        out.println("                        <th>Email</th>");
        out.println("                        <th>User Type</th>");
        out.println("                        <th>Status</th>");
        out.println("                    </tr>");
        out.println("                </thead>");
        out.println("                <tbody>");
        
        for (User user : users) {
            out.println("                <tr>");
            out.println("                    <td>" + user.getUserId() + "</td>");
            out.println("                    <td>" + user.getUsername() + "</td>");
            out.println("                    <td>" + user.getFirstName() + " " + user.getLastName() + "</td>");
            out.println("                    <td>" + user.getEmail() + "</td>");
            out.println("                    <td><span class='user-type-badge " + user.getUserType() + "'>" + user.getUserType() + "</span></td>");
            out.println("                    <td><span class='status-" + (user.isActive() ? "active" : "inactive") + "'>" + (user.isActive() ? "Active" : "Inactive") + "</span></td>");
            out.println("                </tr>");
        }
        
        out.println("                </tbody>");
        out.println("            </table>");
        out.println("        </div>");
    }
    
    private void showHotelsReport(PrintWriter out) {
        List<Hotel> hotels = hotelDAO.getAllHotels();
        
        out.println("        <h3>Hotels Report</h3>");
        out.println("        <div class='report-table-container'>");
        out.println("            <table class='report-table'>");
        out.println("                <thead>");
        out.println("                    <tr>");
        out.println("                        <th>Hotel ID</th>");
        out.println("                        <th>Hotel Name</th>");
        out.println("                        <th>Location</th>");
        out.println("                        <th>Rating</th>");
        out.println("                        <th>Contact Phone</th>");
        out.println("                        <th>Status</th>");
        out.println("                    </tr>");
        out.println("                </thead>");
        out.println("                <tbody>");
        
        for (Hotel hotel : hotels) {
            out.println("                <tr>");
            out.println("                    <td>" + hotel.getHotelId() + "</td>");
            out.println("                    <td>" + hotel.getHotelName() + "</td>");
            out.println("                    <td>" + hotel.getLocation() + "</td>");
            out.println("                    <td>" + hotel.getRating() + " ★</td>");
            out.println("                    <td>" + hotel.getContactPhone() + "</td>");
            out.println("                    <td><span class='status-active'>Active</span></td>");
            out.println("                </tr>");
        }
        
        out.println("                </tbody>");
        out.println("            </table>");
        out.println("        </div>");
    }
    
    // Helper methods
    private int countUsersByType(List<User> users, String userType) {
        return (int) users.stream()
                         .filter(u -> userType.equals(u.getUserType()))
                         .count();
    }
    
    private int getTotalReservations() {
        // Placeholder - would query database
        return 156;
    }
    
    private int getReservationsByStatus(String status) {
        // Placeholder - would query database
        switch (status) {
            case "pending": return 12;
            case "confirmed": return 89;
            case "checked_in": return 25;
            default: return 0;
        }
    }
}
