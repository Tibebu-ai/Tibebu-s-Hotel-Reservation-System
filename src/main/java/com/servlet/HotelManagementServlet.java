package com.servlet;

import com.dao.HotelDAO;
import com.model.Hotel;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Time;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/hotel-management")
public class HotelManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private HotelDAO hotelDAO;
    
    public void init() throws ServletException {
        hotelDAO = new HotelDAO();
    }
    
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
        
        // Check permission
        if (!user.getUserType().equals("admin") && !user.getUserType().equals("hotel_manager")) {
            printHeader(out, "Access Denied", session);
            out.println("<div class='content-container'>");
            printErrorMessage(out, "You don't have permission to access hotel management.");
            out.println("</div>");
            printFooter(out);
            return;
        }
        
        String action = request.getParameter("action");
        
        if (action == null) {
            if (user.getUserType().equals("admin")) {
                showAllHotels(out, session, request);
            } else {
                // FIXED: Hotel managers should see their assigned hotel, not hotels by owner
                showAssignedHotel(out, session, user);
            }
        } else if ("edit".equals(action)) {
            showEditForm(request, response, out, session, user);
        } else if ("update".equals(action)) {
            updateHotel(request, response, session, user);
        } else if ("delete".equals(action)) {
            deleteHotel(request, response, session, user);
        } else if ("toggle".equals(action)) {
            toggleHotelStatus(request, response, session, user);
        }
    }
    
    private void showAllHotels(PrintWriter out, HttpSession session, HttpServletRequest request) {
        List<Hotel> hotels = hotelDAO.getAllHotelsWithInactive();
        
        printHeader(out, "All Hotels", session);
        out.println("<div class='content-container'>");
        printPageHeader(out, "All Hotels", "Manage all registered hotels in the system");
        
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
        
        out.println("    <div class='action-buttons'>");
        out.println("        <a href='register-hotel' class='btn btn-success'><i class='fas fa-plus'></i> Add New Hotel</a>");
        out.println("    </div>");
        
        out.println("    <div class='data-section'>");
        
        if (hotels.isEmpty()) {
            out.println("        <div class='no-data'>");
            out.println("            <p>No hotels found in the system.</p>");
            out.println("        </div>");
        } else {
            out.println("        <div class='table-container'>");
            out.println("            <table class='data-table'>");
            out.println("                <thead>");
            out.println("                    <tr>");
            out.println("                        <th>ID</th>");
            out.println("                        <th>Hotel Name</th>");
            out.println("                        <th>Location</th>");
            out.println("                        <th>Contact Phone</th>");
            out.println("                        <th>Owner ID</th>");
            out.println("                        <th>Assigned Staff</th>");
            out.println("                        <th>Status</th>");
            out.println("                        <th>Actions</th>");
            out.println("                    </tr>");
            out.println("                </thead>");
            out.println("                <tbody>");
            
            for (Hotel hotel : hotels) {
                out.println("                    <tr>");
                out.println("                        <td>" + hotel.getHotelId() + "</td>");
                out.println("                        <td>" + escapeHtml(hotel.getHotelName()) + "</td>");
                out.println("                        <td>" + escapeHtml(hotel.getLocation()) + "</td>");
                out.println("                        <td>" + escapeHtml(hotel.getContactPhone()) + "</td>");
                out.println("                        <td>" + hotel.getOwnerId() + "</td>");
                out.println("                        <td>");
                // FIXED: Add try-catch to handle database connection issues
                try {
                    int staffCount = hotelDAO.getAssignedStaffCount(hotel.getHotelId());
                    out.println("                            <small>" + staffCount + " staff</small>");
                } catch (Exception e) {
                    System.err.println("Error getting staff count for hotel " + hotel.getHotelId() + ": " + e.getMessage());
                    out.println("                            <small>0 staff</small>");
                }
                out.println("                        </td>");
                out.println("                        <td><span class='status-" + (hotel.isActive() ? "active" : "inactive") + "'>" + 
                           (hotel.isActive() ? "Active" : "Inactive") + "</span></td>");
                out.println("                        <td class='actions'>");
                out.println("                            <a href='hotel-management?action=edit&id=" + hotel.getHotelId() + "' class='btn-view'><i class='fas fa-edit'></i> Edit</a>");
                out.println("                            <a href='hotel-management?action=toggle&id=" + hotel.getHotelId() + "&status=" + !hotel.isActive() + "' class='btn " + (hotel.isActive() ? "btn-warning" : "btn-success") + "'>");
                out.println("                                <i class='fas " + (hotel.isActive() ? "fa-pause" : "fa-play") + "'></i> " + (hotel.isActive() ? "Deactivate" : "Activate"));
                out.println("                            </a>");
                out.println("                            <a href='admin/assign-staff?hotelId=" + hotel.getHotelId() + "' class='btn btn-info'><i class='fas fa-user-plus'></i> Assign Staff</a>");
                out.println("                        </td>");
                out.println("                    </tr>");
            }
            
            out.println("                </tbody>");
            out.println("            </table>");
            out.println("        </div>");
        }
        
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    // FIXED: New method for hotel managers to see only their assigned hotel
    private void showAssignedHotel(PrintWriter out, HttpSession session, User user) {
        // Hotel managers should only see their assigned hotel
        if (user.getHotelId() == null) {
            printHeader(out, "No Hotel Assigned", session);
            out.println("<div class='content-container'>");
            printPageHeader(out, "No Hotel Assigned", "You are not assigned to any hotel");
            
            out.println("    <div class='error-message'>");
            out.println("        <h3><i class='fas fa-exclamation-triangle'></i> No Hotel Assignment</h3>");
            out.println("        <p>Your account is not currently assigned to any hotel.</p>");
            out.println("        <p>Please contact the system administrator to get assigned to a hotel.</p>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            return;
        }
        
        Hotel assignedHotel = hotelDAO.getHotelById(user.getHotelId());
        
        if (assignedHotel == null) {
            printHeader(out, "Hotel Not Found", session);
            out.println("<div class='content-container'>");
            printPageHeader(out, "Hotel Not Found", "Your assigned hotel could not be found");
            
            out.println("    <div class='error-message'>");
            out.println("        <h3><i class='fas fa-exclamation-triangle'></i> Hotel Not Found</h3>");
            out.println("        <p>Your assigned hotel (ID: " + user.getHotelId() + ") could not be found in the system.</p>");
            out.println("        <p>Please contact the system administrator to resolve this issue.</p>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            return;
        }
        
        printHeader(out, "My Hotel", session);
        out.println("<div class='content-container'>");
        printPageHeader(out, "My Assigned Hotel", "Manage your assigned hotel - " + escapeHtml(assignedHotel.getHotelName()));
        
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
        
        out.println("    <div class='data-section'>");
        out.println("        <div class='hotel-grid'>");
        
        out.println("            <div class='hotel-card featured'>");
        out.println("                <div class='hotel-header'>");
        out.println("                    <h3>" + escapeHtml(assignedHotel.getHotelName()) + "</h3>");
        out.println("                    <span class='status-badge status-" + (assignedHotel.isActive() ? "active" : "inactive") + "'>" + 
                   (assignedHotel.isActive() ? "Active" : "Inactive") + "</span>");
        out.println("                    <span class='assigned-badge'><i class='fas fa-user-tie'></i> Your Assigned Hotel</span>");
        out.println("                </div>");
        out.println("                <div class='hotel-details'>");
        out.println("                    <p><strong><i class='fas fa-map-marker-alt'></i> Location:</strong> " + escapeHtml(assignedHotel.getLocation()) + "</p>");
        out.println("                    <p><strong><i class='fas fa-phone'></i> Phone:</strong> " + escapeHtml(assignedHotel.getContactPhone()) + "</p>");
        out.println("                    <p><strong><i class='fas fa-envelope'></i> Email:</strong> " + escapeHtml(assignedHotel.getContactEmail()) + "</p>");
        out.println("                    <p><strong><i class='fas fa-star'></i> Rating:</strong> " + assignedHotel.getRating() + " ★</p>");
        out.println("                    <p><strong><i class='fas fa-sign-in-alt'></i> Check-in:</strong> " + (assignedHotel.getCheckInTime() != null ? assignedHotel.getCheckInTime() : "14:00") + "</p>");
        out.println("                    <p><strong><i class='fas fa-sign-out-alt'></i> Check-out:</strong> " + (assignedHotel.getCheckOutTime() != null ? assignedHotel.getCheckOutTime() : "12:00") + "</p>");
        
        if (assignedHotel.getDescription() != null && !assignedHotel.getDescription().isEmpty()) {
            out.println("                    <div class='description-section'>");
            out.println("                        <strong><i class='fas fa-info-circle'></i> Description:</strong>");
            out.println("                        <p>" + escapeHtml(assignedHotel.getDescription()) + "</p>");
            out.println("                    </div>");
        }
        
        if (assignedHotel.getAmenities() != null && !assignedHotel.getAmenities().isEmpty()) {
            out.println("                    <div class='amenities-section'>");
            out.println("                        <strong><i class='fas fa-concierge-bell'></i> Amenities:</strong>");
            out.println("                        <p>" + escapeHtml(assignedHotel.getAmenities()) + "</p>");
            out.println("                    </div>");
        }
        
        out.println("                </div>");
        out.println("                <div class='hotel-actions'>");
        out.println("                    <a href='hotel-management?action=edit&id=" + assignedHotel.getHotelId() + "' class='btn btn-primary'><i class='fas fa-edit'></i> Edit Hotel</a>");
        out.println("                    <a href='admin/rooms?hotelId=" + assignedHotel.getHotelId() + "' class='btn btn-warning'><i class='fas fa-door-open'></i> Manage Rooms</a>");
        out.println("                    <a href='staff/reservations' class='btn btn-info'><i class='fas fa-calendar-check'></i> View Reservations</a>");
        out.println("                    <a href='staff/maintenance' class='btn btn-secondary'><i class='fas fa-tools'></i> Room Maintenance</a>");
        out.println("                </div>");
        out.println("            </div>");
        
        out.println("        </div>");
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void showEditForm(HttpServletRequest request, HttpServletResponse response, 
                             PrintWriter out, HttpSession session, User user) throws IOException {
        try {
            int hotelId = Integer.parseInt(request.getParameter("id"));
            Hotel hotel = hotelDAO.getHotelById(hotelId);
            
            if (hotel == null) {
                session.setAttribute("error", "Hotel not found.");
                response.sendRedirect("hotel-management");
                return;
            }
            
            // FIXED: Enhanced permission check for hotel managers
            if (!canUserManageHotel(user, hotelId)) {
                session.setAttribute("error", "You don't have permission to edit this hotel.");
                response.sendRedirect("hotel-management");
                return;
            }
            
            printHeader(out, "Edit Hotel", session);
            out.println("<div class='content-container'>");
            printPageHeader(out, "Edit Hotel", "Update hotel information");
            
            // Display messages
            String error = (String) session.getAttribute("error");
            if (error != null) {
                printErrorMessage(out, error);
                session.removeAttribute("error");
            }
            
            out.println("    <div class='data-section'>");
            out.println("        <form method='post' action='hotel-management?action=update'>");
            out.println("            <input type='hidden' name='hotelId' value='" + hotel.getHotelId() + "'>");
            
            out.println("            <div class='form-group'>");
            out.println("                <label for='hotelName' class='required-field'>Hotel Name</label>");
            out.println("                <input type='text' id='hotelName' name='hotelName' value='" + escapeHtml(hotel.getHotelName()) + "' required>");
            out.println("            </div>");
            
            out.println("            <div class='form-group'>");
            out.println("                <label for='location' class='required-field'>Location</label>");
            out.println("                <input type='text' id='location' name='location' value='" + escapeHtml(hotel.getLocation()) + "' required>");
            out.println("            </div>");
            
            out.println("            <div class='form-group'>");
            out.println("                <label for='googleMapLink'>Google Map Link</label>");
            out.println("                <input type='url' id='googleMapLink' name='googleMapLink' value='" + (hotel.getGoogleMapLink() != null ? escapeHtml(hotel.getGoogleMapLink()) : "") + "'>");
            out.println("            </div>");
            
            out.println("            <div class='form-group'>");
            out.println("                <label for='rating'>Rating</label>");
            out.println("                <input type='number' id='rating' name='rating' step='0.1' min='0' max='5' value='" + hotel.getRating() + "'>");
            out.println("            </div>");
            
            out.println("            <div class='form-group'>");
            out.println("                <label for='description'>Description</label>");
            out.println("                <textarea id='description' name='description' rows='4'>" + (hotel.getDescription() != null ? escapeHtml(hotel.getDescription()) : "") + "</textarea>");
            out.println("            </div>");
            
            out.println("            <div class='form-row'>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='contactPhone' class='required-field'>Contact Phone</label>");
            out.println("                    <input type='tel' id='contactPhone' name='contactPhone' value='" + escapeHtml(hotel.getContactPhone()) + "' required>");
            out.println("                </div>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='contactEmail' class='required-field'>Contact Email</label>");
            out.println("                    <input type='email' id='contactEmail' name='contactEmail' value='" + escapeHtml(hotel.getContactEmail()) + "' required>");
            out.println("                </div>");
            out.println("            </div>");
            
            out.println("            <div class='form-group'>");
            out.println("                <label for='amenities'>Amenities</label>");
            out.println("                <textarea id='amenities' name='amenities' rows='3' placeholder='WiFi, Parking, Pool, Restaurant...'>" + (hotel.getAmenities() != null ? escapeHtml(hotel.getAmenities()) : "") + "</textarea>");
            out.println("            </div>");
            
            out.println("            <div class='form-row'>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='checkInTime'>Check-in Time</label>");
            out.println("                    <input type='time' id='checkInTime' name='checkInTime' value='" + (hotel.getCheckInTime() != null ? hotel.getCheckInTime() : "14:00") + "'>");
            out.println("                </div>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='checkOutTime'>Check-out Time</label>");
            out.println("                    <input type='time' id='checkOutTime' name='checkOutTime' value='" + (hotel.getCheckOutTime() != null ? hotel.getCheckOutTime() : "12:00") + "'>");
            out.println("                </div>");
            out.println("            </div>");
            
            // Only admin can change active status
            if (user.getUserType().equals("admin")) {
                out.println("            <div class='form-group'>");
                out.println("                <label for='isActive'>Active Status</label>");
                out.println("                <select id='isActive' name='isActive'>");
                out.println("                    <option value='true' " + (hotel.isActive() ? "selected" : "") + ">Active</option>");
                out.println("                    <option value='false' " + (!hotel.isActive() ? "selected" : "") + ">Inactive</option>");
                out.println("                </select>");
                out.println("            </div>");
            }
            
            out.println("            <div class='action-buttons'>");
            out.println("                <button type='submit' class='btn btn-success'><i class='fas fa-save'></i> Update Hotel</button>");
            out.println("                <a href='hotel-management' class='btn btn-secondary'><i class='fas fa-times'></i> Cancel</a>");
            out.println("            </div>");
            
            out.println("        </form>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid hotel ID.");
            response.sendRedirect("hotel-management");
        }
    }
    
    private void updateHotel(HttpServletRequest request, HttpServletResponse response, 
                            HttpSession session, User user) throws IOException {
        try {
            int hotelId = Integer.parseInt(request.getParameter("hotelId"));
            Hotel hotel = hotelDAO.getHotelById(hotelId);
            
            if (hotel == null) {
                session.setAttribute("error", "Hotel not found.");
                response.sendRedirect("hotel-management");
                return;
            }
            
            // FIXED: Enhanced permission check
            if (!canUserManageHotel(user, hotelId)) {
                session.setAttribute("error", "You don't have permission to edit this hotel.");
                response.sendRedirect("hotel-management");
                return;
            }
            
            // Update hotel details
            hotel.setHotelName(request.getParameter("hotelName"));
            hotel.setLocation(request.getParameter("location"));
            hotel.setGoogleMapLink(request.getParameter("googleMapLink"));
            hotel.setRating(Double.parseDouble(request.getParameter("rating")));
            hotel.setDescription(request.getParameter("description"));
            hotel.setContactPhone(request.getParameter("contactPhone"));
            hotel.setContactEmail(request.getParameter("contactEmail"));
            hotel.setAmenities(request.getParameter("amenities"));
            
            // Update times
            String checkInTime = request.getParameter("checkInTime");
            String checkOutTime = request.getParameter("checkOutTime");
            if (checkInTime != null && !checkInTime.isEmpty()) {
                hotel.setCheckInTime(Time.valueOf(checkInTime + ":00"));
            }
            if (checkOutTime != null && !checkOutTime.isEmpty()) {
                hotel.setCheckOutTime(Time.valueOf(checkOutTime + ":00"));
            }
            
            // Only admin can change active status
            if (user.getUserType().equals("admin")) {
                hotel.setActive(Boolean.parseBoolean(request.getParameter("isActive")));
            }
            
            boolean success = hotelDAO.updateHotel(hotel);
            
            if (success) {
                session.setAttribute("message", "Hotel updated successfully!");
            } else {
                session.setAttribute("error", "Failed to update hotel. Please try again.");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Error updating hotel: " + e.getMessage());
        }
        
        response.sendRedirect("hotel-management");
    }
    
    private void toggleHotelStatus(HttpServletRequest request, HttpServletResponse response, 
                                 HttpSession session, User user) throws IOException {
        try {
            int hotelId = Integer.parseInt(request.getParameter("id"));
            boolean newStatus = Boolean.parseBoolean(request.getParameter("status"));
            
            Hotel hotel = hotelDAO.getHotelById(hotelId);
            if (hotel == null) {
                session.setAttribute("error", "Hotel not found.");
                response.sendRedirect("hotel-management");
                return;
            }
            
            // FIXED: Only admin can toggle hotel status
            if (!user.getUserType().equals("admin")) {
                session.setAttribute("error", "Only administrators can modify hotel status.");
                response.sendRedirect("hotel-management");
                return;
            }
            
            hotel.setActive(newStatus);
            boolean success = hotelDAO.updateHotel(hotel);
            
            if (success) {
                session.setAttribute("message", "Hotel " + (newStatus ? "activated" : "deactivated") + " successfully!");
            } else {
                session.setAttribute("error", "Failed to update hotel status.");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid hotel ID.");
        }
        
        response.sendRedirect("hotel-management");
    }
    
    private void deleteHotel(HttpServletRequest request, HttpServletResponse response, 
                           HttpSession session, User user) throws IOException {
        try {
            int hotelId = Integer.parseInt(request.getParameter("id"));
            
            // FIXED: Only admin can delete hotels
            if (!user.getUserType().equals("admin")) {
                session.setAttribute("error", "Only administrators can delete hotels.");
                response.sendRedirect("hotel-management");
                return;
            }
            
            Hotel hotel = hotelDAO.getHotelById(hotelId);
            if (hotel != null) {
                boolean success = hotelDAO.deleteHotel(hotelId);
                if (success) {
                    session.setAttribute("message", "Hotel deleted successfully!");
                } else {
                    session.setAttribute("error", "Failed to delete hotel. It may have existing reservations or rooms.");
                }
            } else {
                session.setAttribute("error", "Hotel not found.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid hotel ID.");
        }
        response.sendRedirect("hotel-management");
    }
    
    // FIXED: Enhanced permission check method
    private boolean canUserManageHotel(User user, int hotelId) {
        if (user == null) return false;
        
        // Admin can manage all hotels
        if ("admin".equals(user.getUserType())) {
            return true;
        }
        
        // Hotel managers can only manage their assigned hotel
        if ("hotel_manager".equals(user.getUserType())) {
            return user.getHotelId() != null && user.getHotelId() == hotelId;
        }
        
        return false;
    }
}