package com.servlet;

import com.dao.HotelDAO;
import com.dao.UserDAO;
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

@WebServlet("/admin/assign-staff")
public class AssignStaffServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private HotelDAO hotelDAO;
    private UserDAO userDAO;
    
    public void init() throws ServletException {
        hotelDAO = new HotelDAO();
        userDAO = new UserDAO();
    }
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("../login");
            return;
        }
        
        // Check permission - only admin can assign staff
        if (!user.getUserType().equals("admin")) {
            printHeader(out, "Access Denied", session);
            out.println("<div class='content-container'>");
            printErrorMessage(out, "You don't have permission to assign staff.");
            out.println("</div>");
            printFooter(out);
            return;
        }
        
        String hotelIdParam = request.getParameter("hotelId");
        if (hotelIdParam == null) {
            session.setAttribute("error", "Hotel ID is required.");
            response.sendRedirect("../hotel-management");
            return;
        }
        
        try {
            int hotelId = Integer.parseInt(hotelIdParam);
            Hotel hotel = hotelDAO.getHotelById(hotelId);
            
            if (hotel == null) {
                session.setAttribute("error", "Hotel not found.");
                response.sendRedirect("../hotel-management");
                return;
            }
            
            String action = request.getParameter("action");
            if ("assign".equals(action)) {
                assignStaff(request, response, session, hotelId);
                return;
            } else if ("unassign".equals(action)) {
                unassignStaff(request, response, session, hotelId);
                return;
            }
            
            showAssignStaffPage(out, session, hotel);
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid hotel ID.");
            response.sendRedirect("../hotel-management");
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "System error: " + e.getMessage());
            response.sendRedirect("../hotel-management");
        }
    }
    
    private void showAssignStaffPage(PrintWriter out, HttpSession session, Hotel hotel) {
        printHeader(out, "Assign Staff - " + hotel.getHotelName(), session);
        out.println("<div class='content-container'>");
        printPageHeader(out, "Assign Staff", "Manage staff assignments for " + escapeHtml(hotel.getHotelName()));
        
        // Display messages
        String message = (String) session.getAttribute("message");
        String error = (String) session.getAttribute("error");
        if (message != null) {
            printSuccessMessage(out, message);
            session.removeAttribute("message");
        }
        if (error != null) {
            printErrorMessage(out, error);
            session.removeAttribute("error");
        }
        
        // Show currently assigned staff
        out.println("    <div class='data-section'>");
        out.println("        <h3><i class='fas fa-users'></i> Currently Assigned Staff</h3>");
        
        List<User> assignedStaff = userDAO.getStaffByHotelId(hotel.getHotelId());
        if (assignedStaff.isEmpty()) {
            out.println("        <div class='no-data'>");
            out.println("            <p>No staff members are currently assigned to this hotel.</p>");
            out.println("        </div>");
        } else {
            out.println("        <div class='table-container'>");
            out.println("            <table class='data-table'>");
            out.println("                <thead>");
            out.println("                    <tr>");
            out.println("                        <th>Staff ID</th>");
            out.println("                        <th>Name</th>");
            out.println("                        <th>Email</th>");
            out.println("                        <th>Position</th>");
            out.println("                        <th>Actions</th>");
            out.println("                    </tr>");
            out.println("                </thead>");
            out.println("                <tbody>");
            
            for (User staff : assignedStaff) {
                out.println("                    <tr>");
                out.println("                        <td>" + staff.getUserId() + "</td>");
                out.println("                        <td>" + escapeHtml(staff.getFirstName() + " " + staff.getLastName()) + "</td>");
                out.println("                        <td>" + escapeHtml(staff.getEmail()) + "</td>");
                out.println("                        <td>" + escapeHtml(staff.getUserType()) + "</td>");
                out.println("                        <td class='actions'>");
                out.println("                            <a href='assign-staff?action=unassign&hotelId=" + hotel.getHotelId() + "&staffId=" + staff.getUserId() + "' class='btn btn-danger' onclick='return confirm(\"Are you sure you want to unassign this staff member?\")'><i class='fas fa-user-times'></i> Unassign</a>");
                out.println("                        </td>");
                out.println("                    </tr>");
            }
            
            out.println("                </tbody>");
            out.println("            </table>");
            out.println("        </div>");
        }
        
        // Show available staff for assignment
        out.println("        <h3><i class='fas fa-user-plus'></i> Available Staff for Assignment</h3>");
        
        List<User> availableStaff = userDAO.getAvailableStaff();
        if (availableStaff.isEmpty()) {
            out.println("        <div class='no-data'>");
            out.println("            <p>No available staff members found.</p>");
            out.println("        </div>");
        } else {
            out.println("        <div class='table-container'>");
            out.println("            <table class='data-table'>");
            out.println("                <thead>");
            out.println("                    <tr>");
            out.println("                        <th>Staff ID</th>");
            out.println("                        <th>Name</th>");
            out.println("                        <th>Email</th>");
            out.println("                        <th>Position</th>");
            out.println("                        <th>Actions</th>");
            out.println("                    </tr>");
            out.println("                </thead>");
            out.println("                <tbody>");
            
            for (User staff : availableStaff) {
                out.println("                    <tr>");
                out.println("                        <td>" + staff.getUserId() + "</td>");
                out.println("                        <td>" + escapeHtml(staff.getFirstName() + " " + staff.getLastName()) + "</td>");
                out.println("                        <td>" + escapeHtml(staff.getEmail()) + "</td>");
                out.println("                        <td>" + escapeHtml(staff.getUserType()) + "</td>");
                out.println("                        <td class='actions'>");
                out.println("                            <a href='assign-staff?action=assign&hotelId=" + hotel.getHotelId() + "&staffId=" + staff.getUserId() + "' class='btn btn-success'><i class='fas fa-user-check'></i> Assign</a>");
                out.println("                        </td>");
                out.println("                    </tr>");
            }
            
            out.println("                </tbody>");
            out.println("            </table>");
            out.println("        </div>");
        }
        
        out.println("        <div class='action-buttons'>");
        out.println("            <a href='../hotel-management' class='btn btn-secondary'><i class='fas fa-arrow-left'></i> Back to Hotel Management</a>");
        out.println("        </div>");
        
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void assignStaff(HttpServletRequest request, HttpServletResponse response, 
                           HttpSession session, int hotelId) throws IOException {
        try {
            int staffId = Integer.parseInt(request.getParameter("staffId"));
            
            boolean success = userDAO.assignStaffToHotel(staffId, hotelId);
            if (success) {
                session.setAttribute("message", "Staff member assigned successfully!");
            } else {
                session.setAttribute("error", "Failed to assign staff member. The staff member may not exist or may already be assigned.");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid staff ID.");
        }
        
        response.sendRedirect("assign-staff?hotelId=" + hotelId);
    }
    
    private void unassignStaff(HttpServletRequest request, HttpServletResponse response, 
                              HttpSession session, int hotelId) throws IOException {
        try {
            int staffId = Integer.parseInt(request.getParameter("staffId"));
            
            boolean success = userDAO.unassignStaffFromHotel(staffId);
            if (success) {
                session.setAttribute("message", "Staff member unassigned successfully!");
            } else {
                session.setAttribute("error", "Failed to unassign staff member.");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid staff ID.");
        }
        
        response.sendRedirect("assign-staff?hotelId=" + hotelId);
    }
}