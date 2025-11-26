package com.servlet;

import com.dao.RoomDAO;
import com.dao.HotelDAO;
import com.model.Room;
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

@WebServlet("/admin/rooms")
public class AdminRoomManagementServlet extends BaseServlet {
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
            response.sendRedirect("../login");
            return;
        }
        
        // FIXED: Allow both admin and hotel_manager users
        if (!"admin".equals(user.getUserType()) && !"hotel_manager".equals(user.getUserType())) {
            out.println("<div class='error-message'>Access denied. You don't have permission to manage rooms.</div>");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("view".equals(action)) {
            viewRoomDetails(out, request, response, session, user);
        } else if ("update".equals(action)) {
            updateRoomStatus(out, request, response, session, user);
        } else if ("edit".equals(action)) {
            showEditRoomForm(out, request, response, session, user);
        } else if ("add".equals(action)) {
            showAddRoomForm(out, session, user);
        } else if ("create".equals(action)) {
            createRoom(out, request, response, session, user);
        } else if ("save".equals(action)) {
            saveRoom(out, request, response, session, user);
        } else if ("delete".equals(action)) {
            deleteRoom(out, request, response, session, user);
        } else {
            listAllRooms(out, request, session, user);
        }
    }
    
    private void listAllRooms(PrintWriter out, HttpServletRequest request, HttpSession session, User user) {
        printHeader(out, "Room Management", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='admin-header'>");
        
        // Different headers based on user type
        if ("admin".equals(user.getUserType())) {
            out.println("        <h2>Room Management - All Hotels</h2>");
            out.println("        <p>Manage rooms across all hotels in the system.</p>");
        } else {
            out.println("        <h2>Room Management - My Hotel</h2>");
            out.println("        <p>Manage rooms in your assigned hotel.</p>");
        }
        out.println("    </div>");
        
        // Get hotels and rooms based on user type
        List<Hotel> hotels;
        List<Room> rooms;
        
        if ("admin".equals(user.getUserType())) {
            // Admin can see all hotels
            hotels = hotelDAO.getAllHotels();
            
            String hotelIdParam = request.getParameter("hotelId");
            if (hotelIdParam != null && !hotelIdParam.isEmpty()) {
                try {
                    int hotelId = Integer.parseInt(hotelIdParam);
                    rooms = roomDAO.getRoomsByHotel(hotelId);
                } catch (NumberFormatException e) {
                    rooms = roomDAO.getAllRooms();
                }
            } else {
                rooms = roomDAO.getAllRooms();
            }
        } else {
            // Hotel manager can only see their assigned hotel
            if (user.getHotelId() == null) {
                out.println("    <div class='error-message'>");
                out.println("        <p>No hotel assigned to your account. Please contact administrator.</p>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            Hotel assignedHotel = hotelDAO.getHotelById(user.getHotelId());
            if (assignedHotel == null) {
                out.println("    <div class='error-message'>");
                out.println("        <p>Your assigned hotel was not found. Please contact administrator.</p>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            hotels = List.of(assignedHotel);
            rooms = roomDAO.getRoomsByHotel(user.getHotelId());
        }
        
        out.println("    <div class='admin-actions'>");
        out.println("        <a href='rooms?action=add' class='btn btn-primary'>Add New Room</a>");
        if ("admin".equals(user.getUserType())) {
            out.println("        <a href='../admin/dashboard' class='btn btn-secondary'>Back to Dashboard</a>");
        } else {
            out.println("        <a href='../hotels' class='btn btn-secondary'>Back to Hotels</a>");
        }
        out.println("    </div>");
        
        // Only show hotel filter for admin users
        if ("admin".equals(user.getUserType())) {
            String hotelIdParam = request.getParameter("hotelId");
            out.println("    <div class='filter-section'>");
            out.println("        <h3>Filter by Hotel</h3>");
            out.println("        <form method='get' class='filter-form'>");
            out.println("            <input type='hidden' name='action' value=''>");
            out.println("            <select name='hotelId' onchange='this.form.submit()'>");
            out.println("                <option value=''>All Hotels</option>");
            for (Hotel hotel : hotels) {
                String selected = "";
                if (hotelIdParam != null && !hotelIdParam.isEmpty() && 
                    String.valueOf(hotel.getHotelId()).equals(hotelIdParam)) {
                    selected = "selected";
                }
                out.println("                <option value='" + hotel.getHotelId() + "' " + selected + ">" + 
                           escapeHtml(hotel.getHotelName()) + "</option>");
            }
            out.println("            </select>");
            out.println("        </form>");
            out.println("    </div>");
            
            if (hotelIdParam != null && !hotelIdParam.isEmpty()) {
                try {
                    int hotelId = Integer.parseInt(hotelIdParam);
                    Hotel filteredHotel = hotelDAO.getHotelById(hotelId);
                    if (filteredHotel != null) {
                        out.println("    <div class='filter-info'>");
                        out.println("        <p>Showing rooms for: <strong>" + escapeHtml(filteredHotel.getHotelName()) + "</strong></p>");
                        out.println("        <a href='rooms' class='btn-small'>Show All Hotels</a>");
                        out.println("    </div>");
                    }
                } catch (NumberFormatException e) {
                    // Ignore invalid hotel ID
                }
            }
        } else {
            // Show hotel manager's hotel info
            Hotel assignedHotel = hotelDAO.getHotelById(user.getHotelId());
            if (assignedHotel != null) {
                out.println("    <div class='hotel-info'>");
                out.println("        <h3>Your Hotel: " + escapeHtml(assignedHotel.getHotelName()) + "</h3>");
                out.println("        <p>Location: " + escapeHtml(assignedHotel.getLocation()) + "</p>");
                out.println("    </div>");
            }
        }
        
        out.println("    <div class='rooms-table'>");
        out.println("    <table class='data-table'>");
        out.println("        <thead>");
        out.println("            <tr>");
        out.println("                <th>Room ID</th>");
        out.println("                <th>Room Number</th>");
        if ("admin".equals(user.getUserType())) {
            out.println("                <th>Hotel</th>");
        }
        out.println("                <th>Type</th>");
        out.println("                <th>Price/Night</th>");
        out.println("                <th>Capacity</th>");
        out.println("                <th>Status</th>");
        out.println("                <th>Maintenance</th>");
        out.println("                <th>Actions</th>");
        out.println("            </tr>");
        out.println("        </thead>");
        out.println("        <tbody>");
        
        if (rooms.isEmpty()) {
            out.println("        <tr>");
            out.println("            <td colspan='" + ("admin".equals(user.getUserType()) ? "9" : "8") + "' style='text-align: center; padding: 2rem;'>");
            if ("admin".equals(user.getUserType()) && request.getParameter("hotelId") != null) {
                out.println("                <p>No rooms found for the selected hotel.</p>");
            } else {
                out.println("                <p>No rooms found.</p>");
            }
            out.println("            </td>");
            out.println("        </tr>");
        } else {
            for (Room room : rooms) {
                Hotel hotel = hotelDAO.getHotelById(room.getHotelId());
                
                out.println("        <tr>");
                out.println("            <td>" + room.getRoomId() + "</td>");
                out.println("            <td>" + escapeHtml(room.getRoomNumber()) + "</td>");
                if ("admin".equals(user.getUserType())) {
                    out.println("            <td>" + (hotel != null ? escapeHtml(hotel.getHotelName()) : "Unknown") + "</td>");
                }
                out.println("            <td>" + escapeHtml(room.getRoomType()) + "</td>");
                out.println("            <td>$" + String.format("%.2f", room.getPricePerNight()) + "</td>");
                out.println("            <td>" + room.getCapacity() + " guests</td>");
                out.println("            <td><span class='status-" + room.getStatus() + "'>" + room.getDisplayStatus() + "</span></td>");
                out.println("            <td><span class='status-" + room.getMaintenanceStatus() + "'>" + room.getDisplayMaintenanceStatus() + "</span></td>");
                out.println("            <td class='action-buttons'>");
                out.println("                <a href='rooms?action=view&id=" + room.getRoomId() + "' class='btn-small' title='View Details'>");
                out.println("                    <i class='fas fa-eye'></i> View");
                out.println("                </a>");
                out.println("                <a href='rooms?action=edit&id=" + room.getRoomId() + "' class='btn-small btn-warning' title='Edit Room'>");
                out.println("                    <i class='fas fa-edit'></i> Edit");
                out.println("                </a>");
                // Only admin can delete rooms
                if ("admin".equals(user.getUserType())) {
                    out.println("                <a href='rooms?action=delete&id=" + room.getRoomId() + "' class='btn-small btn-danger' title='Delete Room' onclick='return confirm(\"Are you sure you want to delete this room?\")'>");
                    out.println("                    <i class='fas fa-trash'></i> Delete");
                    out.println("                </a>");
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
    
    private void viewRoomDetails(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                               HttpSession session, User user) throws IOException {
        try {
            int roomId = Integer.parseInt(request.getParameter("id"));
            Room room = roomDAO.getRoomById(roomId);
            
            if (room == null) {
                response.sendRedirect("rooms");
                return;
            }
            
            // Security check for hotel managers
            if ("hotel_manager".equals(user.getUserType()) && user.getHotelId() != room.getHotelId()) {
                out.println("<div class='error-message'>You can only view rooms in your assigned hotel.</div>");
                return;
            }
            
            Hotel hotel = hotelDAO.getHotelById(room.getHotelId());
            
            printHeader(out, "Room Details - " + room.getRoomNumber(), session);
            out.println("<div class='content-container'>");
            out.println("    <h2>Room Details</h2>");
            out.println("    <div class='room-details admin-view'>");
            
            out.println("        <div class='detail-section'>");
            out.println("            <h3>Basic Information</h3>");
            out.println("            <div class='detail-grid'>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Room ID:</label>");
            out.println("                    <span>" + room.getRoomId() + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Room Number:</label>");
            out.println("                    <span>" + escapeHtml(room.getRoomNumber()) + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Hotel:</label>");
            out.println("                    <span>" + (hotel != null ? escapeHtml(hotel.getHotelName()) : "Unknown") + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Room Type:</label>");
            out.println("                    <span>" + escapeHtml(room.getRoomType()) + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Price/Night:</label>");
            out.println("                    <span>$" + String.format("%.2f", room.getPricePerNight()) + "</span>");
            out.println("                </div>");
            out.println("            </div>");
            out.println("        </div>");
            
            out.println("        <div class='detail-section'>");
            out.println("            <h3>Room Specifications</h3>");
            out.println("            <div class='detail-grid'>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Capacity:</label>");
            out.println("                    <span>" + room.getCapacity() + " guests</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Max Guests:</label>");
            out.println("                    <span>" + room.getMaxGuests() + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Bed Type:</label>");
            out.println("                    <span>" + escapeHtml(room.getBedType()) + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Room Size:</label>");
            out.println("                    <span>" + escapeHtml(room.getSize()) + "</span>");
            out.println("                </div>");
            out.println("            </div>");
            out.println("        </div>");
            
            out.println("        <div class='detail-section'>");
            out.println("            <h3>Current Status</h3>");
            out.println("            <div class='detail-grid'>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Room Status:</label>");
            out.println("                    <span class='status-" + room.getStatus() + "'>" + room.getDisplayStatus() + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Maintenance Status:</label>");
            out.println("                    <span class='status-" + room.getMaintenanceStatus() + "'>" + room.getDisplayMaintenanceStatus() + "</span>");
            out.println("                </div>");
            out.println("                <div class='detail-item'>");
            out.println("                    <label>Created At:</label>");
            out.println("                    <span>" + (room.getCreatedAt() != null ? room.getCreatedAt() : "N/A") + "</span>");
            out.println("                </div>");
            out.println("            </div>");
            out.println("        </div>");
            
            if (room.getFeatures() != null && !room.getFeatures().isEmpty()) {
                out.println("        <div class='detail-section'>");
                out.println("            <h3>Features</h3>");
                out.println("            <p>" + escapeHtml(room.getFeatures()) + "</p>");
                out.println("        </div>");
            }
            
            if (room.isUnderMaintenance()) {
                out.println("        <div class='detail-section'>");
                out.println("            <h3>Maintenance Information</h3>");
                out.println("            <div class='detail-grid'>");
                if (room.getMaintenanceReason() != null && !room.getMaintenanceReason().isEmpty()) {
                    out.println("                <div class='detail-item'>");
                    out.println("                    <label>Reason:</label>");
                    out.println("                    <span>" + escapeHtml(room.getMaintenanceReason()) + "</span>");
                    out.println("                </div>");
                }
                if (room.getMaintenanceDescription() != null && !room.getMaintenanceDescription().isEmpty()) {
                    out.println("                <div class='detail-item'>");
                    out.println("                    <label>Description:</label>");
                    out.println("                    <span>" + escapeHtml(room.getMaintenanceDescription()) + "</span>");
                    out.println("                </div>");
                }
                if (room.getMaintenanceStartDate() != null) {
                    out.println("                <div class='detail-item'>");
                    out.println("                    <label>Start Date:</label>");
                    out.println("                    <span>" + room.getMaintenanceStartDate() + "</span>");
                    out.println("                </div>");
                }
                if (room.getMaintenanceEndDate() != null) {
                    out.println("                <div class='detail-item'>");
                    out.println("                    <label>End Date:</label>");
                    out.println("                    <span>" + room.getMaintenanceEndDate() + "</span>");
                    out.println("                </div>");
                }
                out.println("            </div>");
                out.println("        </div>");
            }
            
            out.println("        <div class='admin-actions'>");
            out.println("            <a href='rooms' class='btn btn-secondary'>Back to List</a>");
            out.println("            <a href='rooms?action=edit&id=" + room.getRoomId() + "' class='btn btn-warning'>Edit Room</a>");
            if (room.isAvailable()) {
                out.println("            <a href='rooms?action=update&id=" + room.getRoomId() + "&status=on process' class='btn btn-info'>Set to Maintenance</a>");
            } else if (room.isUnderMaintenance()) {
                out.println("            <a href='rooms?action=update&id=" + room.getRoomId() + "&status=free' class='btn btn-success'>Set to Available</a>");
            }
            out.println("        </div>");
            
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            response.sendRedirect("rooms");
        }
    }
    
    private void showEditRoomForm(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                 HttpSession session, User user) throws IOException {
        try {
            int roomId = Integer.parseInt(request.getParameter("id"));
            Room room = roomDAO.getRoomById(roomId);
            
            if (room == null) {
                response.sendRedirect("rooms");
                return;
            }
            
            // Security check for hotel managers
            if ("hotel_manager".equals(user.getUserType()) && user.getHotelId() != room.getHotelId()) {
                out.println("<div class='error-message'>You can only edit rooms in your assigned hotel.</div>");
                return;
            }
            
            Hotel hotel = hotelDAO.getHotelById(room.getHotelId());
            List<Hotel> hotels;
            
            // Hotel managers can only see their assigned hotel
            if ("admin".equals(user.getUserType())) {
                hotels = hotelDAO.getAllHotels();
            } else {
                if (user.getHotelId() == null) {
                    out.println("<div class='error-message'>No hotel assigned to your account.</div>");
                    return;
                }
                Hotel assignedHotel = hotelDAO.getHotelById(user.getHotelId());
                hotels = assignedHotel != null ? List.of(assignedHotel) : List.of();
            }
            
            printHeader(out, "Edit Room - " + room.getRoomNumber(), session);
            out.println("<div class='content-container'>");
            out.println("    <h2>Edit Room</h2>");
            out.println("    <div class='edit-room-form'>");
            
            out.println("        <form method='post' action='rooms?action=save' class='room-form'>");
            out.println("            <input type='hidden' name='roomId' value='" + room.getRoomId() + "'>");
            
            out.println("            <div class='form-section'>");
            out.println("                <h3>Basic Information</h3>");
            out.println("                <div class='form-grid'>");
            out.println("                    <div class='form-group'>");
            out.println("                        <label for='hotelId'>Hotel:</label>");
            out.println("                        <select id='hotelId' name='hotelId' required " + 
                       ("hotel_manager".equals(user.getUserType()) ? "disabled" : "") + ">");
            out.println("                            <option value=''>Select Hotel</option>");
            for (Hotel h : hotels) {
                String selected = (h.getHotelId() == room.getHotelId()) ? "selected" : "";
                out.println("                            <option value='" + h.getHotelId() + "' " + selected + ">" + 
                           escapeHtml(h.getHotelName()) + "</option>");
            }
            out.println("                        </select>");
            // Add hidden field for hotel managers
            if ("hotel_manager".equals(user.getUserType())) {
                out.println("                        <input type='hidden' name='hotelId' value='" + user.getHotelId() + "'>");
            }
            out.println("                    </div>");
            out.println("                    <div class='form-group'>");
            out.println("                        <label for='roomNumber'>Room Number:</label>");
            out.println("                        <input type='text' id='roomNumber' name='roomNumber' value='" + 
                       escapeHtml(room.getRoomNumber()) + "' required>");
            out.println("                    </div>");
            out.println("                    <div class='form-group'>");
            out.println("                        <label for='roomType'>Room Type:</label>");
            out.println("                        <input type='text' id='roomType' name='roomType' value='" + 
                       escapeHtml(room.getRoomType()) + "' required>");
            out.println("                    </div>");
            out.println("                    <div class='form-group'>");
            out.println("                        <label for='pricePerNight'>Price per Night:</label>");
            out.println("                        <input type='number' id='pricePerNight' name='pricePerNight' step='0.01' min='0' value='" + 
                       String.format("%.2f", room.getPricePerNight()) + "' required>");
            out.println("                    </div>");
            out.println("                </div>");
            out.println("            </div>");
            
            out.println("            <div class='form-section'>");
            out.println("                <h3>Room Specifications</h3>");
            out.println("                <div class='form-grid'>");
            out.println("                    <div class='form-group'>");
            out.println("                        <label for='capacity'>Capacity:</label>");
            out.println("                        <input type='number' id='capacity' name='capacity' min='1' value='" + 
                       room.getCapacity() + "' required>");
            out.println("                    </div>");
            out.println("                    <div class='form-group'>");
            out.println("                        <label for='maxGuests'>Max Guests:</label>");
            out.println("                        <input type='number' id='maxGuests' name='maxGuests' min='1' value='" + 
                       room.getMaxGuests() + "' required>");
            out.println("                    </div>");
            out.println("                    <div class='form-group'>");
            out.println("                        <label for='size'>Room Size:</label>");
            out.println("                        <input type='text' id='size' name='size' value='" + 
                       escapeHtml(room.getSize()) + "' placeholder='e.g., 25 sqm'>");
            out.println("                    </div>");
            out.println("                    <div class='form-group'>");
            out.println("                        <label for='bedType'>Bed Type:</label>");
            out.println("                        <input type='text' id='bedType' name='bedType' value='" + 
                       escapeHtml(room.getBedType()) + "' placeholder='e.g., Queen Bed'>");
            out.println("                    </div>");
            out.println("                </div>");
            out.println("            </div>");
            
            out.println("            <div class='form-section'>");
            out.println("                <h3>Additional Information</h3>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='features'>Features:</label>");
            out.println("                    <textarea id='features' name='features' rows='4' placeholder='Enter room features and amenities'>" + 
                       escapeHtml(room.getFeatures()) + "</textarea>");
            out.println("                </div>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='status'>Room Status:</label>");
            out.println("                    <select id='status' name='status'>");
            out.println("                        <option value='free' " + ("free".equals(room.getStatus()) ? "selected" : "") + ">Available</option>");
            out.println("                        <option value='on process' " + ("on process".equals(room.getStatus()) ? "selected" : "") + ">On Process</option>");
            out.println("                        <option value='reserved' " + ("reserved".equals(room.getStatus()) ? "selected" : "") + ">Reserved</option>");
            out.println("                    </select>");
            out.println("                </div>");
            out.println("            </div>");
            
            out.println("            <div class='form-actions'>");
            out.println("                <button type='submit' class='btn btn-primary'>Save Changes</button>");
            out.println("                <a href='rooms?action=view&id=" + room.getRoomId() + "' class='btn btn-secondary'>Cancel</a>");
            out.println("            </div>");
            out.println("        </form>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            response.sendRedirect("rooms");
        }
    }
    
    private void saveRoom(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                         HttpSession session, User user) throws IOException {
        try {
            int roomId = Integer.parseInt(request.getParameter("roomId"));
            int hotelId = Integer.parseInt(request.getParameter("hotelId"));
            String roomNumber = request.getParameter("roomNumber");
            String roomType = request.getParameter("roomType");
            double pricePerNight = Double.parseDouble(request.getParameter("pricePerNight"));
            int capacity = Integer.parseInt(request.getParameter("capacity"));
            int maxGuests = Integer.parseInt(request.getParameter("maxGuests"));
            String size = request.getParameter("size");
            String bedType = request.getParameter("bedType");
            String features = request.getParameter("features");
            String status = request.getParameter("status");
            
            // Security check for hotel managers
            if ("hotel_manager".equals(user.getUserType()) && user.getHotelId() != hotelId) {
                out.println("<div class='error-message'>You can only edit rooms in your assigned hotel.</div>");
                return;
            }
            
            // Get existing room to preserve some fields
            Room existingRoom = roomDAO.getRoomById(roomId);
            if (existingRoom == null) {
                response.sendRedirect("rooms");
                return;
            }
            
            // Update room object
            Room room = new Room();
            room.setRoomId(roomId);
            room.setHotelId(hotelId);
            room.setRoomNumber(roomNumber);
            room.setRoomType(roomType);
            room.setPricePerNight(pricePerNight);
            room.setCapacity(capacity);
            room.setMaxGuests(maxGuests);
            room.setSize(size);
            room.setBedType(bedType);
            room.setFeatures(features);
            room.setStatus(status);
            room.setImages(existingRoom.getImages());
            room.setMaintenanceStatus(existingRoom.getMaintenanceStatus());
            
            boolean success = roomDAO.updateRoom(room);
            
            if (success) {
                session.setAttribute("successMessage", "Room updated successfully!");
                response.sendRedirect("rooms?action=view&id=" + roomId);
            } else {
                printHeader(out, "Update Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error-message'>");
                out.println("        <h2>Update Failed</h2>");
                out.println("        <p>Sorry, there was an error updating the room.</p>");
                out.println("        <a href='rooms?action=edit&id=" + roomId + "' class='btn'>Try Again</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("rooms");
        }
    }
    
    private void updateRoomStatus(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                           HttpSession session, User user) throws IOException {
        try {
            int roomId = Integer.parseInt(request.getParameter("id"));
            String status = request.getParameter("status");
            
            // Security check for hotel managers
            if ("hotel_manager".equals(user.getUserType())) {
                Room room = roomDAO.getRoomById(roomId);
                if (room != null && user.getHotelId() != room.getHotelId()) {
                    out.println("<div class='error-message'>You can only update rooms in your assigned hotel.</div>");
                    return;
                }
            }
            
            if (status != null) {
                boolean success = roomDAO.updateRoomStatus(roomId, status);
                
                if (success) {
                    session.setAttribute("successMessage", "Room status updated successfully!");
                    response.sendRedirect("rooms");
                } else {
                    printHeader(out, "Update Failed", session);
                    out.println("<div class='content-container'>");
                    out.println("    <div class='error-message'>");
                    out.println("        <h2>Update Failed</h2>");
                    out.println("        <p>Sorry, there was an error updating the room status.</p>");
                    out.println("        <a href='rooms' class='btn'>Back to Rooms</a>");
                    out.println("    </div>");
                    out.println("</div>");
                    printFooter(out);
                }
            } else {
                response.sendRedirect("rooms");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("rooms");
        }
    }
    
    private void deleteRoom(PrintWriter out, HttpServletRequest request, HttpServletResponse response,
                          HttpSession session, User user) throws IOException {
        try {
            int roomId = Integer.parseInt(request.getParameter("id"));
            
            // Only admin can delete rooms
            if (!"admin".equals(user.getUserType())) {
                out.println("<div class='error-message'>Only administrators can delete rooms.</div>");
                return;
            }
            
            // In a real application, you would have a delete method in RoomDAO
            // For now, we'll just redirect back
            session.setAttribute("successMessage", "Delete functionality would be implemented here");
            response.sendRedirect("rooms");
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("rooms");
        }
    }
    
    private void showAddRoomForm(PrintWriter out, HttpSession session, User user) {
    	if ("hotel_manager".equals(user.getUserType()) && user.getHotelId() == null) {
            out.println("<div class='error-message'>No hotel assigned to your account. Please contact administrator.</div>");
            return;
        }
        
        List<Hotel> hotels;
        
        // Hotel managers can only add rooms to their assigned hotel
        if ("admin".equals(user.getUserType())) {
            hotels = hotelDAO.getAllHotels();
        } else {
            Hotel assignedHotel = hotelDAO.getHotelById(user.getHotelId());
            if (assignedHotel == null) {
                out.println("<div class='error-message'>Your assigned hotel was not found. Please contact administrator.</div>");
                return;
            }
            hotels = List.of(assignedHotel);
        }
        
        printHeader(out, "Add New Room", session);
        out.println("<div class='content-container'>");
        out.println("    <h2>Add New Room</h2>");
        out.println("    <form method='post' action='rooms?action=create' class='room-form'>");
        out.println("        <div class='form-section'>");
        out.println("            <h3>Basic Information</h3>");
        out.println("            <div class='form-grid'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='hotelId'>Hotel:</label>");
        out.println("                    <select id='hotelId' name='hotelId' required " + 
                   ("hotel_manager".equals(user.getUserType()) ? "disabled" : "") + ">");
        out.println("                        <option value=''>Select Hotel</option>");
        for (Hotel hotel : hotels) {
            out.println("                        <option value='" + hotel.getHotelId() + "' " + 
                       ("hotel_manager".equals(user.getUserType()) ? "selected" : "") + ">" + 
                       escapeHtml(hotel.getHotelName()) + "</option>");
        }
        out.println("                    </select>");
        // Add hidden field for hotel managers
        if ("hotel_manager".equals(user.getUserType())) {
            out.println("                    <input type='hidden' name='hotelId' value='" + user.getHotelId() + "'>");
        }
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='roomNumber'>Room Number:</label>");
        out.println("                    <input type='text' id='roomNumber' name='roomNumber' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='roomType'>Room Type:</label>");
        out.println("                    <input type='text' id='roomType' name='roomType' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='pricePerNight'>Price per Night:</label>");
        out.println("                    <input type='number' id='pricePerNight' name='pricePerNight' step='0.01' min='0' required>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='form-section'>");
        out.println("            <h3>Room Specifications</h3>");
        out.println("            <div class='form-grid'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='capacity'>Capacity:</label>");
        out.println("                    <input type='number' id='capacity' name='capacity' value='2' min='1' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='maxGuests'>Max Guests:</label>");
        out.println("                    <input type='number' id='maxGuests' name='maxGuests' value='2' min='1' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='size'>Room Size:</label>");
        out.println("                    <input type='text' id='size' name='size' placeholder='e.g., 25 sqm'>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='bedType'>Bed Type:</label>");
        out.println("                    <input type='text' id='bedType' name='bedType' placeholder='e.g., Queen Bed'>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='form-section'>");
        out.println("            <h3>Additional Information</h3>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='features'>Features:</label>");
        out.println("                <textarea id='features' name='features' rows='4' placeholder='Enter room features and amenities'></textarea>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='form-actions'>");
        out.println("            <button type='submit' class='btn btn-primary'>Create Room</button>");
        out.println("            <a href='rooms' class='btn btn-secondary'>Cancel</a>");
        out.println("        </div>");
        out.println("    </form>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void createRoom(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                          HttpSession session, User user) throws IOException {
        try {
            int hotelId = Integer.parseInt(request.getParameter("hotelId"));
            String roomNumber = request.getParameter("roomNumber");
            String roomType = request.getParameter("roomType");
            double pricePerNight = Double.parseDouble(request.getParameter("pricePerNight"));
            int capacity = Integer.parseInt(request.getParameter("capacity"));
            int maxGuests = Integer.parseInt(request.getParameter("maxGuests"));
            String size = request.getParameter("size");
            String bedType = request.getParameter("bedType");
            String features = request.getParameter("features");
            
            // Security check for hotel managers
            if ("hotel_manager".equals(user.getUserType()) && user.getHotelId() != hotelId) {
                out.println("<div class='error-message'>You can only add rooms to your assigned hotel.</div>");
                return;
            }
            if (roomDAO.isRoomNumberExists(hotelId, roomNumber)) {
                session.setAttribute("errorMessage", "Room number " + roomNumber + " already exists in this hotel.");
                response.sendRedirect("rooms?action=add");
                return;
            }
            Room room = new Room();
            room.setHotelId(hotelId);
            room.setRoomNumber(roomNumber.trim());
            room.setRoomType(roomType.trim());
            room.setPricePerNight(pricePerNight);
            room.setCapacity(capacity);
            room.setMaxGuests(maxGuests);
            room.setSize(size != null ? size.trim() : "");
            room.setBedType(bedType != null ? bedType.trim() : "");
            room.setFeatures(features != null ? features.trim() : "");
            room.setStatus("free");
            room.setMaintenanceStatus("completed");
            
            boolean success = roomDAO.addRoom(room);
            
            if (success) {
                session.setAttribute("successMessage", "Room created successfully!");
                response.sendRedirect("rooms");
            } else {
                printHeader(out, "Create Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error-message'>");
                out.println("        <h2>Create Failed</h2>");
                out.println("        <p>Sorry, there was an error creating the room.</p>");
                out.println("        <a href='rooms?action=add' class='btn'>Try Again</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("rooms?action=add");
        }
    }
    
    @Override
    public void printHeader(PrintWriter out, String title, HttpSession session) {
        super.printHeader(out, title, session);
        
        String successMessage = (String) session.getAttribute("successMessage");
        if (successMessage != null) {
            out.println("<div class='success-message'>");
            out.println("    <p>" + escapeHtml(successMessage) + "</p>");
            out.println("</div>");
            session.removeAttribute("successMessage");
        }
    }
}