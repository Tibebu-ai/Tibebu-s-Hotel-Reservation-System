package com.servlet;

import com.dao.RoomDAO;
import com.model.Room;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/staff/maintenance")
public class RoomMaintenanceServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private RoomDAO roomDAO;
    
    public void init() throws ServletException {
        roomDAO = new RoomDAO();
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
        
        if ("update".equals(action)) {
            updateRoomStatus(out, request, response, session, user);
        } else if ("maintenance".equals(action)) {
            manageMaintenance(out, request, response, session, user);
        } else {
            showRoomMaintenance(out, session, user);
        }
    }
    
    private boolean isStaffUser(User user) {
        return "hotel_manager".equals(user.getUserType()) || 
               "receptionist".equals(user.getUserType()) ||
               "admin".equals(user.getUserType());
    }
    
    private void showRoomMaintenance(PrintWriter out, HttpSession session, User user) {
        printHeader(out, "Room Maintenance", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='staff-header'>");
        out.println("        <h2>Room Maintenance</h2>");
        out.println("        <p>Manage room status and maintenance for your hotel.</p>");
        out.println("    </div>");
        
        // Check if user has a hotel assigned
        if (user.getHotelId() == null) {
            out.println("    <div class='error'>");
            out.println("        <h3>No Hotel Assigned</h3>");
            out.println("        <p>Your account is not assigned to any hotel. Please contact administrator.</p>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            return;
        }
        
        // SECURITY: Only get rooms for staff's hotel
        List<Room> rooms = roomDAO.getRoomsByHotel(user.getHotelId());
        System.out.println("DEBUG: Loaded " + rooms.size() + " rooms for hotel ID: " + user.getHotelId());
        
        out.println("    <div class='rooms-grid'>");
        
        if (rooms.isEmpty()) {
            out.println("    <div class='no-rooms'>");
            out.println("        <p>No rooms found for your hotel.</p>");
            out.println("    </div>");
        } else {
            for (Room room : rooms) {
                // FIXED: Use null-safe status methods
                String status = room.getStatus();
                String displayStatus = room.getDisplayStatus();
                String statusClass = status.replace(" ", "-");
                String maintenanceStatus = room.getMaintenanceStatus();
                
                out.println("    <div class='room-card status-" + statusClass + "'>");
                out.println("        <div class='room-header'>");
                out.println("            <h3>Room " + escapeHtml(room.getRoomNumber()) + "</h3>");
                out.println("            <span class='room-type'>" + escapeHtml(room.getRoomType()) + "</span>");
                out.println("        </div>");
                out.println("        <div class='room-details'>");
                out.println("            <p><strong>Type:</strong> " + escapeHtml(room.getRoomType()) + "</p>");
                out.println("            <p><strong>Capacity:</strong> " + room.getCapacity() + " guests</p>");
                out.println("            <p><strong>Price:</strong> $" + String.format("%.2f", room.getPricePerNight()) + "/night</p>");
                out.println("            <p><strong>Bed:</strong> " + escapeHtml(room.getBedType()) + "</p>");
                out.println("        </div>");
                out.println("        <div class='room-status'>");
                out.println("            <span class='status-badge status-" + statusClass + "'>" + displayStatus + "</span>");
                // FIXED: Show maintenance status if applicable
                if (room.isUnderMaintenance()) {
                    out.println("            <span class='maintenance-badge'>" + room.getDisplayMaintenanceStatus() + "</span>");
                }
                out.println("        </div>");
                
                // Show maintenance info if room is under maintenance
                if (room.isUnderMaintenance() && room.getMaintenanceReason() != null) {
                    out.println("        <div class='maintenance-info'>");
                    out.println("            <p><strong>Maintenance:</strong> " + escapeHtml(room.getMaintenanceReason()) + "</p>");
                    if (room.getMaintenanceDescription() != null && !room.getMaintenanceDescription().isEmpty()) {
                        out.println("            <p><strong>Details:</strong> " + escapeHtml(room.getMaintenanceDescription()) + "</p>");
                    }
                    if (room.getMaintenanceStartDate() != null) {
                        out.println("            <p><strong>Start Date:</strong> " + room.getMaintenanceStartDate() + "</p>");
                    }
                    out.println("        </div>");
                }
                
                out.println("        <div class='room-actions'>");
                out.println("            <form method='post' action='maintenance?action=update' class='status-form'>");
                out.println("                <input type='hidden' name='roomId' value='" + room.getRoomId() + "'>");
                out.println("                <select name='status' onchange='this.form.submit()'>");
                out.println("                    <option value='free' " + ("free".equals(status) ? "selected" : "") + ">Free</option>");
                out.println("                    <option value='on process' " + ("on process".equals(status) ? "selected" : "") + ">On Process</option>");
                out.println("                    <option value='reserved' " + ("reserved".equals(status) ? "selected" : "") + ">Reserved</option>");
                out.println("                </select>");
                out.println("            </form>");
                
                // Maintenance action buttons
                out.println("            <div class='maintenance-buttons'>");
                if ("free".equals(status)) {
                    out.println("                <a href='maintenance?action=maintenance&roomId=" + room.getRoomId() + "&type=schedule' class='btn btn-warning'>Schedule Maintenance</a>");
                } else if ("on process".equals(status) && "in_progress".equals(maintenanceStatus)) {
                    out.println("                <a href='maintenance?action=maintenance&roomId=" + room.getRoomId() + "&type=complete' class='btn btn-success'>Complete Maintenance</a>");
                    out.println("                <a href='maintenance?action=maintenance&roomId=" + room.getRoomId() + "&type=cancel' class='btn btn-secondary'>Cancel Maintenance</a>");
                }
                out.println("            </div>");
                out.println("        </div>");
                out.println("    </div>");
            }
        }
        
        out.println("    </div>");
        
        // FIXED: Add maintenance form for detailed scheduling
        out.println("    <div class='maintenance-form-section'>");
        out.println("        <h3>Schedule Detailed Maintenance</h3>");
        out.println("        <form method='post' action='maintenance?action=maintenance' class='detailed-maintenance-form'>");
        out.println("            <input type='hidden' name='type' value='schedule_detailed'>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='roomId'>Select Room:</label>");
        out.println("                <select id='roomId' name='roomId' required>");
        out.println("                    <option value=''>Select a room</option>");
        for (Room room : rooms) {
            if ("free".equals(room.getStatus())) {
                out.println("                    <option value='" + room.getRoomId() + "'>" + 
                           escapeHtml(room.getRoomNumber()) + " - " + escapeHtml(room.getRoomType()) + "</option>");
            }
        }
        out.println("                </select>");
        out.println("            </div>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='maintenanceReason'>Reason:</label>");
        out.println("                <input type='text' id='maintenanceReason' name='maintenanceReason' required placeholder='Enter maintenance reason'>");
        out.println("            </div>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='maintenanceDescription'>Description:</label>");
        out.println("                <textarea id='maintenanceDescription' name='maintenanceDescription' placeholder='Enter maintenance details'></textarea>");
        out.println("            </div>");
        out.println("            <button type='submit' class='btn btn-warning'>Schedule Maintenance</button>");
        out.println("        </form>");
        out.println("    </div>");
        
        out.println("    <div class='maintenance-legend'>");
        out.println("        <h4>Status Legend:</h4>");
        out.println("        <div class='legend-items'>");
        out.println("            <div class='legend-item'><span class='status-badge status-free'></span> Free - Available for booking</div>");
        out.println("            <div class='legend-item'><span class='status-badge status-on-process'></span> On Process - Reservation or maintenance in progress</div>");
        out.println("            <div class='legend-item'><span class='status-badge status-reserved'></span> Reserved - Booked and occupied</div>");
        out.println("        </div>");
        out.println("        <h4>Maintenance Legend:</h4>");
        out.println("        <div class='legend-items'>");
        out.println("            <div class='legend-item'><span class='maintenance-badge scheduled'></span> Scheduled - Maintenance scheduled</div>");
        out.println("            <div class='legend-item'><span class='maintenance-badge in_progress'></span> In Progress - Maintenance ongoing</div>");
        out.println("            <div class='legend-item'><span class='maintenance-badge completed'></span> Completed - Maintenance finished</div>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("</div>");
        printFooter(out);
    }
    
    private void updateRoomStatus(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                 HttpSession session, User user) throws IOException {
        String roomIdParam = request.getParameter("roomId");
        String status = request.getParameter("status");
        
        if (roomIdParam == null || roomIdParam.isEmpty() || status == null) {
            response.sendRedirect("maintenance");
            return;
        }
        
        try {
            int roomId = Integer.parseInt(roomIdParam);
            
            // Get the room and verify it belongs to staff's hotel
            Room room = roomDAO.getRoomById(roomId);
            if (room == null) {
                response.sendRedirect("maintenance");
                return;
            }
            
            // SECURITY CHECK: Verify room belongs to staff's hotel
            if (user.getHotelId() == null || room.getHotelId() != user.getHotelId()) {
                printHeader(out, "Update Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error'>");
                out.println("        <h2>Update Failed</h2>");
                out.println("        <p>Unauthorized: You cannot modify rooms from other hotels.</p>");
                out.println("        <a href='maintenance' class='btn'>Back to Maintenance</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            // FIXED: Use roomId instead of roomNumber
            boolean success = roomDAO.updateRoomStatus(roomId, status);
            
            if (success) {
                // Add success message to session
                session.setAttribute("successMessage", "Room status updated successfully!");
                response.sendRedirect("maintenance");
            } else {
                printHeader(out, "Update Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error'>");
                out.println("        <h2>Update Failed</h2>");
                out.println("        <p>Sorry, there was an error updating the room status.</p>");
                out.println("        <a href='maintenance' class='btn'>Back to Maintenance</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
            }
            
        } catch (NumberFormatException e) {
            response.sendRedirect("maintenance");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("maintenance");
        }
    }
    
    private void manageMaintenance(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                  HttpSession session, User user) throws IOException {
        String roomIdParam = request.getParameter("roomId");
        String maintenanceType = request.getParameter("type");
        String detailedType = request.getParameter("type");
        
        if (roomIdParam == null || roomIdParam.isEmpty() || maintenanceType == null) {
            response.sendRedirect("maintenance");
            return;
        }
        
        try {
            int roomId = Integer.parseInt(roomIdParam);
            
            // Get the room and verify it belongs to staff's hotel
            Room room = roomDAO.getRoomById(roomId);
            if (room == null) {
                response.sendRedirect("maintenance");
                return;
            }
            
            // SECURITY CHECK: Verify room belongs to staff's hotel
            if (user.getHotelId() == null || room.getHotelId() != user.getHotelId()) {
                printHeader(out, "Maintenance Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error'>");
                out.println("        <h2>Maintenance Failed</h2>");
                out.println("        <p>Unauthorized: You cannot manage maintenance for rooms from other hotels.</p>");
                out.println("        <a href='maintenance' class='btn'>Back to Maintenance</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            boolean success = false;
            String successMessage = "";
            
            if ("schedule".equals(maintenanceType)) {
                // Quick schedule maintenance
                success = roomDAO.setRoomUnderMaintenance(
                    roomId, 
                    "Scheduled maintenance", 
                    "Room taken offline for scheduled maintenance",
                    user.getUserId()
                );
                successMessage = "Maintenance scheduled successfully!";
                
            } else if ("schedule_detailed".equals(maintenanceType)) {
                // Detailed schedule maintenance with custom reason
                String reason = request.getParameter("maintenanceReason");
                String description = request.getParameter("maintenanceDescription");
                
                if (reason == null || reason.trim().isEmpty()) {
                    reason = "Scheduled maintenance";
                }
                if (description == null || description.trim().isEmpty()) {
                    description = "Room taken offline for maintenance";
                }
                
                success = roomDAO.setRoomUnderMaintenance(
                    roomId, 
                    reason, 
                    description,
                    user.getUserId()
                );
                successMessage = "Detailed maintenance scheduled successfully!";
                
            } else if ("complete".equals(maintenanceType)) {
                // Complete maintenance
                success = roomDAO.completeMaintenance(roomId);
                successMessage = "Maintenance completed successfully!";
                
            } else if ("cancel".equals(maintenanceType)) {
                // Cancel maintenance
                success = roomDAO.cancelMaintenance(roomId);
                successMessage = "Maintenance cancelled successfully!";
            }
            
            if (success) {
                session.setAttribute("successMessage", successMessage);
                response.sendRedirect("maintenance");
            } else {
                printHeader(out, "Maintenance Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error'>");
                out.println("        <h2>Maintenance Failed</h2>");
                out.println("        <p>Sorry, there was an error processing the maintenance request.</p>");
                out.println("        <a href='maintenance' class='btn'>Back to Maintenance</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
            }
            
        } catch (NumberFormatException e) {
            response.sendRedirect("maintenance");
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("maintenance");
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