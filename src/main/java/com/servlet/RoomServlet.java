package com.servlet;

import com.dao.RoomDAO;
import com.dao.HotelDAO;
import com.model.Room;
import com.model.Hotel;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Date;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/rooms")
public class RoomServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private RoomDAO roomDAO;
    private HotelDAO hotelDAO;
    
    public void init() throws ServletException {
        roomDAO = new RoomDAO();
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
        
        String action = request.getParameter("action");
        String userType = user.getUserType();
        
        if ("view".equals(action)) {
            viewRoomDetails(out, request, session, user);
        } else if ("available".equals(action)) {
            showAvailableRooms(out, request, session, user);
        } else if ("maintenance".equals(action) && isStaffUser(user)) {
            handleRoomMaintenance(out, request, response, session, user);
        } else {
            showAllRooms(out, request, session, user);
        }
    }
    
    private boolean isStaffUser(User user) {
        return "hotel_manager".equals(user.getUserType()) || 
               "receptionist".equals(user.getUserType()) ||
               "admin".equals(user.getUserType());
    }
    
    private void showAllRooms(PrintWriter out, HttpServletRequest request, HttpSession session, User user) {
        printHeader(out, "All Rooms", session);
        
        out.println("<div class='content-container'>");
        out.println("    <div class='page-header'>");
        out.println("        <h2>All Rooms</h2>");
        out.println("        <p>Browse our complete room inventory</p>");
        out.println("    </div>");
        
        // Get all rooms
        List<Room> rooms = roomDAO.getAllRooms();
        
        if (rooms.isEmpty()) {
            out.println("    <div class='no-data'>");
            out.println("        <p>No rooms found in the system.</p>");
            out.println("    </div>");
        } else {
            out.println("    <div class='rooms-grid'>");
            for (Room room : rooms) {
                Hotel hotel = hotelDAO.getHotelById(room.getHotelId());
                String hotelName = hotel != null ? hotel.getHotelName() : "Hotel #" + room.getHotelId();
                
                // FIXED: Use null-safe status methods
                String status = room.getStatus();
                String displayStatus = room.getDisplayStatus();
                String statusClass = status.replace(" ", "-");
                boolean isUnderMaintenance = room.isUnderMaintenance();
                
                out.println("    <div class='room-card status-" + statusClass + "'>");
                out.println("        <div class='room-header'>");
                out.println("            <h3>Room " + escapeHtml(room.getRoomNumber()) + "</h3>");
                out.println("            <span class='room-type'>" + escapeHtml(room.getRoomType()) + "</span>");
                out.println("        </div>");
                out.println("        <div class='room-details'>");
                out.println("            <p><strong>Hotel:</strong> " + escapeHtml(hotelName) + "</p>");
                out.println("            <p><strong>Type:</strong> " + escapeHtml(room.getRoomType()) + "</p>");
                out.println("            <p><strong>Capacity:</strong> " + room.getCapacity() + " guests</p>");
                out.println("            <p><strong>Price:</strong> $" + room.getPricePerNight() + "/night</p>");
                out.println("            <p><strong>Bed:</strong> " + escapeHtml(room.getBedType()) + "</p>");
                out.println("            <p><strong>Size:</strong> " + escapeHtml(room.getSize()) + "</p>");
                out.println("        </div>");
                out.println("        <div class='room-status'>");
                out.println("            <span class='status-badge status-" + statusClass + "'>" + displayStatus + "</span>");
                // FIXED: Show maintenance badge if applicable
                if (isUnderMaintenance) {
                    out.println("            <span class='maintenance-badge'>" + room.getDisplayMaintenanceStatus() + "</span>");
                }
                out.println("        </div>");
                
                // Show maintenance info if room is under maintenance
                if (isUnderMaintenance && room.getMaintenanceReason() != null) {
                    out.println("        <div class='maintenance-info'>");
                    out.println("            <p><strong>Maintenance:</strong> " + escapeHtml(room.getMaintenanceReason()) + "</p>");
                    if (room.getMaintenanceEndDate() != null) {
                        out.println("            <p><strong>Until:</strong> " + room.getMaintenanceEndDate() + "</p>");
                    }
                    out.println("        </div>");
                }
                
                out.println("        <div class='room-actions'>");
                if (isStaffUser(user)) {
                    out.println("            <a href='rooms?action=maintenance&roomId=" + room.getRoomId() + "' class='btn btn-warning'>Manage Maintenance</a>");
                }
                if (room.isAvailable()) {
                    out.println("            <a href='reservations?action=new&hotelId=" + room.getHotelId() + "&roomId=" + room.getRoomId() + "' class='btn btn-success'>Book Now</a>");
                }
                out.println("            <a href='rooms?action=view&id=" + room.getRoomId() + "' class='btn'>View Details</a>");
                out.println("        </div>");
                out.println("    </div>");
            }
            out.println("    </div>");
        }
        
        out.println("</div>");
        printFooter(out);
    }
    
    private void showAvailableRooms(PrintWriter out, HttpServletRequest request, HttpSession session, User user) {
        String hotelIdParam = request.getParameter("hotelId");
        if (hotelIdParam == null || hotelIdParam.isEmpty()) {
            out.println("<div class='error-message'>Hotel ID is required</div>");
            return;
        }
        
        try {
            int hotelId = Integer.parseInt(hotelIdParam);
            Hotel hotel = hotelDAO.getHotelById(hotelId);
            
            printHeader(out, "Available Rooms - " + (hotel != null ? hotel.getHotelName() : "Hotel"), session);
            
            out.println("<div class='content-container'>");
            out.println("    <div class='page-header'>");
            out.println("        <h2>Available Rooms</h2>");
            if (hotel != null) {
                out.println("        <p>at " + escapeHtml(hotel.getHotelName()) + " - " + escapeHtml(hotel.getLocation()) + "</p>");
            }
            out.println("    </div>");
            
            // FIXED: Use safe method to get available rooms
            List<Room> availableRooms = roomDAO.getAvailableRoomsByHotelSafe(hotelId);
            
            if (availableRooms.isEmpty()) {
                out.println("    <div class='no-data'>");
                out.println("        <p>No available rooms found for this hotel.</p>");
                out.println("        <a href='hotels' class='btn'>Back to Hotels</a>");
                out.println("    </div>");
            } else {
                out.println("    <div class='rooms-grid'>");
                for (Room room : availableRooms) {
                    out.println("    <div class='room-card status-free'>");
                    out.println("        <div class='room-header'>");
                    out.println("            <h3>Room " + escapeHtml(room.getRoomNumber()) + "</h3>");
                    out.println("            <span class='room-type'>" + escapeHtml(room.getRoomType()) + "</span>");
                    out.println("        </div>");
                    out.println("        <div class='room-details'>");
                    out.println("            <p><strong>Type:</strong> " + escapeHtml(room.getRoomType()) + "</p>");
                    out.println("            <p><strong>Capacity:</strong> " + room.getCapacity() + " guests</p>");
                    out.println("            <p><strong>Price:</strong> $" + room.getPricePerNight() + "/night</p>");
                    out.println("            <p><strong>Bed:</strong> " + escapeHtml(room.getBedType()) + "</p>");
                    out.println("            <p><strong>Size:</strong> " + escapeHtml(room.getSize()) + "</p>");
                    if (room.getFeatures() != null && !room.getFeatures().isEmpty()) {
                        out.println("            <p><strong>Features:</strong> " + escapeHtml(room.getFeatures()) + "</p>");
                    }
                    out.println("        </div>");
                    out.println("        <div class='room-status'>");
                    out.println("            <span class='status-badge status-free'>Available</span>");
                    out.println("        </div>");
                    out.println("        <div class='room-actions'>");
                    out.println("            <a href='reservations?action=new&hotelId=" + hotelId + "&roomId=" + room.getRoomId() + "' class='btn btn-success'>Book Now</a>");
                    out.println("            <a href='rooms?action=view&id=" + room.getRoomId() + "' class='btn'>View Details</a>");
                    out.println("        </div>");
                    out.println("    </div>");
                }
                out.println("    </div>");
            }
            
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            out.println("<div class='error-message'>Invalid Hotel ID</div>");
        }
    }
    
    private void viewRoomDetails(PrintWriter out, HttpServletRequest request, HttpSession session, User user) {
        String roomIdParam = request.getParameter("id");
        if (roomIdParam == null || roomIdParam.isEmpty()) {
            out.println("<div class='error-message'>Room ID is required</div>");
            return;
        }
        
        try {
            int roomId = Integer.parseInt(roomIdParam);
            Room room = roomDAO.getRoomById(roomId);
            
            if (room == null) {
                out.println("<div class='error-message'>Room not found</div>");
                return;
            }
            
            Hotel hotel = hotelDAO.getHotelById(room.getHotelId());
            
            printHeader(out, "Room " + room.getRoomNumber() + " Details", session);
            
            out.println("<div class='content-container'>");
            out.println("    <div class='reservation-details'>");
            out.println("        <div class='detail-section'>");
            out.println("            <h2>Room " + escapeHtml(room.getRoomNumber()) + " - " + escapeHtml(room.getRoomType()) + "</h2>");
            out.println("            <div class='room-status'>");
            // FIXED: Use null-safe status methods
            out.println("                <span class='status-badge status-" + room.getStatus().replace(" ", "-") + "'>" + room.getDisplayStatus() + "</span>");
            if (room.isUnderMaintenance()) {
                out.println("                <span class='maintenance-badge'>" + room.getDisplayMaintenanceStatus() + "</span>");
            }
            out.println("            </div>");
            out.println("        </div>");
            
            out.println("        <div class='detail-grid'>");
            out.println("            <div class='detail-group'>");
            out.println("                <h3>Room Information</h3>");
            out.println("                <div class='detail-item'><label>Room Number:</label><span>" + escapeHtml(room.getRoomNumber()) + "</span></div>");
            out.println("                <div class='detail-item'><label>Room Type:</label><span>" + escapeHtml(room.getRoomType()) + "</span></div>");
            out.println("                <div class='detail-item'><label>Price per Night:</label><span>$" + room.getPricePerNight() + "</span></div>");
            out.println("                <div class='detail-item'><label>Capacity:</label><span>" + room.getCapacity() + " guests</span></div>");
            out.println("                <div class='detail-item'><label>Max Guests:</label><span>" + room.getMaxGuests() + "</span></div>");
            out.println("            </div>");
            
            out.println("            <div class='detail-group'>");
            out.println("                <h3>Room Specifications</h3>");
            out.println("                <div class='detail-item'><label>Size:</label><span>" + escapeHtml(room.getSize()) + "</span></div>");
            out.println("                <div class='detail-item'><label>Bed Type:</label><span>" + escapeHtml(room.getBedType()) + "</span></div>");
            out.println("                <div class='detail-item'><label>Status:</label><span class='status status-" + room.getStatus().replace(" ", "-") + "'>" + room.getDisplayStatus() + "</span></div>");
            out.println("            </div>");
            out.println("        </div>");
            
            if (room.getFeatures() != null && !room.getFeatures().isEmpty()) {
                out.println("        <div class='detail-group'>");
                out.println("            <h3>Room Features</h3>");
                out.println("            <p>" + escapeHtml(room.getFeatures()) + "</p>");
                out.println("        </div>");
            }
            
            // Show maintenance information if available
            if (room.getMaintenanceReason() != null) {
                out.println("        <div class='detail-group maintenance-info'>");
                out.println("            <h3>Maintenance Information</h3>");
                out.println("            <div class='detail-item'><label>Reason:</label><span>" + escapeHtml(room.getMaintenanceReason()) + "</span></div>");
                if (room.getMaintenanceDescription() != null) {
                    out.println("            <div class='detail-item'><label>Description:</label><span>" + escapeHtml(room.getMaintenanceDescription()) + "</span></div>");
                }
                if (room.getMaintenanceStartDate() != null) {
                    out.println("            <div class='detail-item'><label>Start Date:</label><span>" + room.getMaintenanceStartDate() + "</span></div>");
                }
                if (room.getMaintenanceEndDate() != null) {
                    out.println("            <div class='detail-item'><label>Expected End:</label><span>" + room.getMaintenanceEndDate() + "</span></div>");
                }
                if (room.getMaintenanceStatus() != null) {
                    out.println("            <div class='detail-item'><label>Maintenance Status:</label><span>" + room.getDisplayMaintenanceStatus() + "</span></div>");
                }
                out.println("        </div>");
            }
            
            if (hotel != null) {
                out.println("        <div class='detail-group'>");
                out.println("            <h3>Hotel Information</h3>");
                out.println("            <div class='detail-item'><label>Hotel:</label><span>" + escapeHtml(hotel.getHotelName()) + "</span></div>");
                out.println("            <div class='detail-item'><label>Location:</label><span>" + escapeHtml(hotel.getLocation()) + "</span></div>");
                out.println("            <div class='detail-item'><label>Contact:</label><span>" + escapeHtml(hotel.getContactPhone()) + "</span></div>");
                out.println("        </div>");
            }
            
            out.println("        <div class='action-buttons'>");
            if (room.isAvailable()) {
                out.println("            <a href='reservations?action=new&hotelId=" + room.getHotelId() + "&roomId=" + room.getRoomId() + "' class='btn btn-success'>Book This Room</a>");
            }
            if (isStaffUser(user)) {
                out.println("            <a href='rooms?action=maintenance&roomId=" + room.getRoomId() + "' class='btn btn-warning'>Manage Maintenance</a>");
            }
            out.println("            <a href='hotels' class='btn btn-secondary'>Back to Hotels</a>");
            out.println("        </div>");
            out.println("    </div>");
            out.println("</div>");
            
            printFooter(out);
            
        } catch (NumberFormatException e) {
            out.println("<div class='error-message'>Invalid Room ID</div>");
        }
    }
    
    private void handleRoomMaintenance(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                     HttpSession session, User user) throws IOException {
        String roomIdParam = request.getParameter("roomId");
        String maintenanceAction = request.getParameter("maintenanceAction");
        
        if (roomIdParam == null || roomIdParam.isEmpty()) {
            out.println("<div class='error-message'>Room ID is required for maintenance</div>");
            return;
        }
        
        try {
            int roomId = Integer.parseInt(roomIdParam);
            Room room = roomDAO.getRoomById(roomId);
            
            if (room == null) {
                out.println("<div class='error-message'>Room not found</div>");
                return;
            }
            
            if ("schedule".equals(maintenanceAction)) {
                // Handle maintenance scheduling
                scheduleMaintenance(out, request, response, session, user, room);
            } else if ("complete".equals(maintenanceAction)) {
                // Complete maintenance and set room back to free
                completeMaintenance(out, request, response, session, user, room);
            } else if ("cancel".equals(maintenanceAction)) {
                // Cancel maintenance
                cancelMaintenance(out, request, response, session, user, room);
            } else {
                // Show maintenance management form
                showMaintenanceForm(out, session, user, room);
            }
            
        } catch (NumberFormatException e) {
            out.println("<div class='error-message'>Invalid Room ID</div>");
        }
    }
    
    private void showMaintenanceForm(PrintWriter out, HttpSession session, User user, Room room) {
        printHeader(out, "Room Maintenance - Room " + room.getRoomNumber(), session);
        
        out.println("<div class='content-container'>");
        out.println("    <div class='page-header'>");
        out.println("        <h2>Room Maintenance Management</h2>");
        out.println("        <p>Room " + room.getRoomNumber() + " - " + room.getRoomType() + "</p>");
        out.println("    </div>");
        
        out.println("    <div class='reservation-details'>");
        
        // Current status
        out.println("        <div class='detail-group'>");
        out.println("            <h3>Current Status</h3>");
        out.println("            <div class='detail-item'><label>Room Status:</label><span class='status status-" + room.getStatus().replace(" ", "-") + "'>" + room.getDisplayStatus() + "</span></div>");
        if (room.getMaintenanceReason() != null) {
            out.println("            <div class='detail-item'><label>Maintenance Reason:</label><span>" + escapeHtml(room.getMaintenanceReason()) + "</span></div>");
            out.println("            <div class='detail-item'><label>Maintenance Status:</label><span>" + room.getDisplayMaintenanceStatus() + "</span></div>");
        }
        out.println("        </div>");
        
        // Maintenance scheduling form (only show if room is free)
        if ("free".equals(room.getStatus())) {
            out.println("        <div class='detail-group'>");
            out.println("            <h3>Schedule Maintenance</h3>");
            out.println("            <form method='post' action='rooms?action=maintenance&roomId=" + room.getRoomId() + "&maintenanceAction=schedule'>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='maintenanceReason'>Maintenance Reason *</label>");
            out.println("                    <input type='text' id='maintenanceReason' name='maintenanceReason' required>");
            out.println("                </div>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='maintenanceDescription'>Description</label>");
            out.println("                    <textarea id='maintenanceDescription' name='maintenanceDescription' rows='4'></textarea>");
            out.println("                </div>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='maintenanceStartDate'>Start Date *</label>");
            out.println("                    <input type='date' id='maintenanceStartDate' name='maintenanceStartDate' required>");
            out.println("                </div>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='maintenanceEndDate'>Expected End Date *</label>");
            out.println("                    <input type='date' id='maintenanceEndDate' name='maintenanceEndDate' required>");
            out.println("                </div>");
            out.println("                <button type='submit' class='btn btn-warning'>Schedule Maintenance</button>");
            out.println("            </form>");
            out.println("        </div>");
        }
        
        // Complete maintenance option (only show if room is under maintenance)
        if (room.isUnderMaintenance()) {
            out.println("        <div class='detail-group'>");
            out.println("            <h3>Complete Maintenance</h3>");
            out.println("            <p>Mark this room as available after maintenance completion.</p>");
            out.println("            <form method='post' action='rooms?action=maintenance&roomId=" + room.getRoomId() + "&maintenanceAction=complete'>");
            out.println("                <button type='submit' class='btn btn-success'>Complete Maintenance</button>");
            out.println("            </form>");
            out.println("        </div>");
            
            out.println("        <div class='detail-group'>");
            out.println("            <h3>Cancel Maintenance</h3>");
            out.println("            <p>Cancel the scheduled maintenance and make room available immediately.</p>");
            out.println("            <form method='post' action='rooms?action=maintenance&roomId=" + room.getRoomId() + "&maintenanceAction=cancel'>");
            out.println("                <button type='submit' class='btn btn-danger'>Cancel Maintenance</button>");
            out.println("            </form>");
            out.println("        </div>");
        }
        
        out.println("        <div class='action-buttons'>");
        out.println("            <a href='rooms?action=view&id=" + room.getRoomId() + "' class='btn btn-secondary'>Back to Room Details</a>");
        out.println("            <a href='rooms' class='btn'>View All Rooms</a>");
        out.println("        </div>");
        
        out.println("    </div>");
        out.println("</div>");
        
        printFooter(out);
    }
    
    private void scheduleMaintenance(PrintWriter out, HttpServletRequest request, HttpServletResponse response,
                                   HttpSession session, User user, Room room) throws IOException {
        try {
            String reason = request.getParameter("maintenanceReason");
            String description = request.getParameter("maintenanceDescription");
            String startDate = request.getParameter("maintenanceStartDate");
            String endDate = request.getParameter("maintenanceEndDate");
            
            if (reason == null || startDate == null || endDate == null) {
                out.println("<div class='error-message'>All required fields must be filled</div>");
                return;
            }
            
            // Schedule maintenance
            boolean maintenanceScheduled = roomDAO.scheduleMaintenance(
                room.getRoomId(), 
                Date.valueOf(startDate), 
                Date.valueOf(endDate), 
                reason, 
                description, 
                user.getUserId()
            );
            
            if (maintenanceScheduled) {
                session.setAttribute("successMessage", "Maintenance scheduled successfully!");
                response.sendRedirect("rooms?action=view&id=" + room.getRoomId());
            } else {
                out.println("<div class='error-message'>Failed to schedule maintenance</div>");
            }
            
        } catch (Exception e) {
            out.println("<div class='error-message'>Error: " + e.getMessage() + "</div>");
        }
    }
    
    private void completeMaintenance(PrintWriter out, HttpServletRequest request, HttpServletResponse response,
                                   HttpSession session, User user, Room room) throws IOException {
        // Complete maintenance and set room back to free
        boolean maintenanceCompleted = roomDAO.completeMaintenance(room.getRoomId());
        
        if (maintenanceCompleted) {
            session.setAttribute("successMessage", "Maintenance completed successfully!");
            response.sendRedirect("rooms?action=view&id=" + room.getRoomId());
        } else {
            out.println("<div class='error-message'>Failed to complete maintenance</div>");
        }
    }
    
    private void cancelMaintenance(PrintWriter out, HttpServletRequest request, HttpServletResponse response,
                                 HttpSession session, User user, Room room) throws IOException {
        // Cancel maintenance and set room back to free
        boolean maintenanceCancelled = roomDAO.cancelMaintenance(room.getRoomId());
        
        if (maintenanceCancelled) {
            session.setAttribute("successMessage", "Maintenance cancelled successfully!");
            response.sendRedirect("rooms?action=view&id=" + room.getRoomId());
        } else {
            out.println("<div class='error-message'>Failed to cancel maintenance</div>");
        }
    }
    
    // FIXED: Add success message display at the top of the page
    @Override
    public void printHeader(PrintWriter out, String title, HttpSession session) {
        super.printHeader(out, title, session);
        
        // Display success message if exists
        String successMessage = (String) session.getAttribute("successMessage");
        if (successMessage != null) {
            out.println("<div class='success-message'>");
            out.println("    <p>" + escapeHtml(successMessage) + "</p>");
            out.println("</div>");
            // Remove the message after displaying
            session.removeAttribute("successMessage");
        }
    }
}