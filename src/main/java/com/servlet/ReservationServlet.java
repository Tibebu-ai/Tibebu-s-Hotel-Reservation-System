package com.servlet;
import com.dao.ReservationDAO;
import com.dao.RoomDAO;
import com.dao.HotelDAO;
import com.dao.UserDAO;
import com.model.Reservation;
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

@WebServlet("/reservations")
public class ReservationServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private ReservationDAO reservationDAO;
    private RoomDAO roomDAO;
    private HotelDAO hotelDAO;
    private UserDAO userDAO;
    
    public void init() throws ServletException {
        reservationDAO = new ReservationDAO();
        roomDAO = new RoomDAO();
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
            response.sendRedirect("login");
            return;
        }
        
        String action = request.getParameter("action");
        String userType = user.getUserType();
        
        // Route based on user type and action
        if ("new".equals(action)) {
            showNewReservationForm(out, request, session, user);
        } else if ("create".equals(action)) {
            createReservation(out, request, response, session, user);
        } else if ("view".equals(action)) {
            viewReservation(out, request, session, user);
        } else if ("cancel".equals(action)) {
            cancelReservation(out, request, response, session, user);
        } else if ("manage".equals(action) && "admin".equals(userType)) {
            manageReservations(out, request, session, user);
        } else if ("testdb".equals(action)) {
            testDatabase(out, session);
            return;
        } else {
            // Default: show user's reservations or admin management based on role
            if ("admin".equals(userType) || "hotel_manager".equals(userType) || "receptionist".equals(userType)) {
                manageReservations(out, request, session, user);
            } else {
                listUserReservations(out, session, user);
            }
        }
    }
    
    // === COMMON METHODS ===
    
    private void showNewReservationForm(PrintWriter out, HttpServletRequest request, HttpSession session, User user) {
        String hotelIdParam = request.getParameter("hotelId");
        if (hotelIdParam == null || hotelIdParam.isEmpty()) {
            out.println("<div class='error'>Hotel ID is required</div>");
            return;
        }
        
        try {
            int hotelId = Integer.parseInt(hotelIdParam);
            printHeader(out, "New Reservation", session);
            out.println("<div class='content-container'>");
            out.println("    <h2>Make New Reservation</h2>");
            
            // FIXED: Use safe method to get available rooms
            List<Room> availableRooms = roomDAO.getAvailableRoomsByHotelSafe(hotelId);
            
            out.println("    <form method='post' action='reservations?action=create' id='reservationForm'>");
            out.println("        <input type='hidden' name='hotelId' value='" + hotelId + "'>");
            
            // Display hotel information
            Hotel hotel = hotelDAO.getHotelById(hotelId);
            if (hotel != null) {
                out.println("        <div class='hotel-info-card'>");
                out.println("            <h3>" + escapeHtml(hotel.getHotelName()) + "</h3>");
                out.println("            <p><strong>Location:</strong> " + escapeHtml(hotel.getLocation()) + "</p>");
                out.println("            <p><strong>Rating:</strong> " + hotel.getRating() + " ★</p>");
                out.println("        </div>");
            }
            
            out.println("        <div class='form-group'>");
            out.println("            <label for='customerFirstName'>First Name *</label>");
            out.println("            <input type='text' id='customerFirstName' name='customerFirstName' value='" + 
                   (user.getUserType().equals("customer") ? escapeHtml(user.getFirstName()) : "") + "' required>");
            out.println("        </div>");
            out.println("        <div class='form-group'>");
            out.println("            <label for='customerLastName'>Last Name *</label>");
            out.println("            <input type='text' id='customerLastName' name='customerLastName' value='" + 
                   (user.getUserType().equals("customer") ? escapeHtml(user.getLastName()) : "") + "' required>");
            out.println("        </div>");
            out.println("        <div class='form-group'>");
            out.println("            <label for='customerPhone'>Phone *</label>");
            out.println("            <input type='tel' id='customerPhone' name='customerPhone' value='" + 
                   (user.getUserType().equals("customer") ? escapeHtml(user.getPhone()) : "") + "' required>");
            out.println("        </div>");
            out.println("        <div class='form-group'>");
            out.println("            <label for='customerEmail'>Email</label>");
            out.println("            <input type='email' id='customerEmail' name='customerEmail' value='" + 
                   (user.getUserType().equals("customer") ? escapeHtml(user.getEmail()) : "") + "'>");
            out.println("        </div>");
            out.println("        <div class='form-group'>");
            out.println("            <label for='customerAddress'>Address</label>");
            out.println("            <textarea id='customerAddress' name='customerAddress' rows='3' placeholder='Your complete address'></textarea>");
            out.println("        </div>");
            
            // Room Selection Section
            out.println("        <div class='room-selection-section'>");
            out.println("            <h3>Select Your Room</h3>");
            
            if (availableRooms.isEmpty()) {
                out.println("            <div class='no-rooms-available'>");
                out.println("                <p>❌ No available rooms found for this hotel.</p>");
                out.println("                <p>Please try another hotel or check back later.</p>");
                out.println("            </div>");
            } else {
                out.println("            <div class='available-rooms-grid'>");
                
                for (Room room : availableRooms) {
                    // FIXED: Use null-safe methods
                    out.println("            <div class='room-option'>");
                    out.println("                <input type='radio' id='room_" + room.getRoomId() + "' name='roomId' value='" + room.getRoomId() + "' required class='room-radio' data-price='" + room.getPricePerNight() + "'>");
                    out.println("                <label for='room_" + room.getRoomId() + "' class='room-label'>");
                    out.println("                    <div class='room-header'>");
                    out.println("                        <h4>Room " + escapeHtml(room.getRoomNumber()) + " - " + escapeHtml(room.getRoomType()) + "</h4>");
                    out.println("                        <span class='room-price'>$" + String.format("%.2f", room.getPricePerNight()) + "/night</span>");
                    out.println("                    </div>");
                    out.println("                    <div class='room-details'>");
                    out.println("                        <p><strong>Capacity:</strong> " + room.getCapacity() + " guest" + (room.getCapacity() > 1 ? "s" : "") + "</p>");
                    out.println("                        <p><strong>Bed Type:</strong> " + escapeHtml(room.getBedType()) + "</p>");
                    out.println("                        <p><strong>Size:</strong> " + escapeHtml(room.getSize()) + "</p>");
                    if (room.getFeatures() != null && !room.getFeatures().isEmpty()) {
                        out.println("                        <p><strong>Features:</strong> " + escapeHtml(room.getFeatures()) + "</p>");
                    }
                    out.println("                    </div>");
                    out.println("                    <div class='room-status available'>");
                    out.println("                        ✅ Available");
                    out.println("                    </div>");
                    out.println("                </label>");
                    out.println("            </div>");
                }
                
                out.println("            </div>");
            }
            out.println("        </div>");
            
            out.println("        <div class='form-group'>");
            out.println("            <label for='checkInDate'>Check-in Date *</label>");
            out.println("            <input type='date' id='checkInDate' name='checkInDate' required>");
            out.println("        </div>");
            out.println("        <div class='form-group'>");
            out.println("            <label for='checkOutDate'>Check-out Date *</label>");
            out.println("            <input type='date' id='checkOutDate' name='checkOutDate' required>");
            out.println("        </div>");
            out.println("        <div class='form-group'>");
            out.println("            <label for='numberOfGuests'>Number of Guests *</label>");
            out.println("            <input type='number' id='numberOfGuests' name='numberOfGuests' min='1' max='10' value='1' required>");
            out.println("        </div>");
            out.println("        <div class='form-group'>");
            out.println("            <label for='specialRequests'>Special Requests</label>");
            out.println("            <textarea id='specialRequests' name='specialRequests' rows='4' placeholder='Any special requirements or preferences'></textarea>");
            out.println("        </div>");
            
            out.println("        <div class='price-summary'>");
            out.println("            <h3>Price Summary</h3>");
            out.println("            <p>Room Price: $<span id='roomPrice'>0.00</span> per night</p>");
            out.println("            <p>Number of Nights: <span id='nightsCount'>0</span></p>");
            out.println("            <p><strong>Total Amount: $<span id='totalAmount'>0.00</span></strong></p>");
            out.println("        </div>");
            
            if (!availableRooms.isEmpty()) {
                out.println("        <button type='submit' class='btn' id='submitBtn'>Make Reservation</button>");
            }
            out.println("        <a href='hotels' class='btn btn-secondary'>Back to Hotels</a>");
            out.println("    </form>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            out.println("<div class='error-message'>Invalid Hotel ID</div>");
        }
    }
    
    private void createReservation(PrintWriter out, HttpServletRequest request, HttpServletResponse response, HttpSession session, User user) throws IOException {
        try {
            System.out.println("DEBUG: Starting reservation creation from form...");
            
            // Validate required parameters
            String roomIdParam = request.getParameter("roomId");
            String hotelIdParam = request.getParameter("hotelId");
            String checkInDate = request.getParameter("checkInDate");
            String checkOutDate = request.getParameter("checkOutDate");
            
            if (roomIdParam == null || hotelIdParam == null || checkInDate == null || checkOutDate == null) {
                throw new Exception("Missing required reservation parameters");
            }
            
            // FIXED: Validate room availability before creating reservation
            int roomId = Integer.parseInt(roomIdParam);
            Room room = roomDAO.getRoomById(roomId);
            if (room == null || !room.isAvailable()) {
                throw new Exception("Selected room is no longer available");
            }
            
            Reservation reservation = new Reservation();
            reservation.setUserId(user.getUserId());
            reservation.setCustomerFirstName(request.getParameter("customerFirstName"));
            reservation.setCustomerLastName(request.getParameter("customerLastName"));
            reservation.setCustomerPhone(request.getParameter("customerPhone"));
            reservation.setCustomerEmail(request.getParameter("customerEmail"));
            reservation.setCustomerAddress(request.getParameter("customerAddress"));
            reservation.setHotelId(Integer.parseInt(hotelIdParam));
            reservation.setRoomId(roomId);
            reservation.setCheckInDate(Date.valueOf(checkInDate));
            reservation.setCheckOutDate(Date.valueOf(checkOutDate));
            reservation.setNumberOfGuests(Integer.parseInt(request.getParameter("numberOfGuests")));
            reservation.setSpecialRequests(request.getParameter("specialRequests"));
            
            // FIXED: Set room price from the actual room
            reservation.setRoomPrice(room.getPricePerNight());
            
            System.out.println("DEBUG: Reservation object created:");
            System.out.println("  User ID: " + reservation.getUserId());
            System.out.println("  Hotel ID: " + reservation.getHotelId());
            System.out.println("  Room ID: " + reservation.getRoomId());
            System.out.println("  Check-in: " + reservation.getCheckInDate());
            System.out.println("  Check-out: " + reservation.getCheckOutDate());
            System.out.println("  Room Price: " + reservation.getRoomPrice());
            System.out.println("  Status: on process");
            
            boolean success = reservationDAO.createReservation(reservation);
            
            printHeader(out, "Reservation Result", session);
            out.println("<div class='content-container'>");
            if (success) {
                out.println("    <div class='success-message'>");
                out.println("        <h2>Reservation Created Successfully!</h2>");
                out.println("        <p>Your reservation has been created with code: <strong>" + reservation.getReservationCode() + "</strong></p>");
                out.println("        <p>Please proceed with payment to confirm your reservation.</p>");
                out.println("        <div class='action-buttons'>");
                out.println("            <a href='payment?reservationId=" + reservation.getReservationId() + "' class='btn'>Make Payment</a>");
                out.println("            <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn btn-secondary'>View Reservation</a>");
                out.println("            <a href='reservations' class='btn btn-secondary'>My Reservations</a>");
                out.println("        </div>");
                out.println("    </div>");
            } else {
                out.println("    <div class='error-message'>");
                out.println("        <h2>Reservation Failed</h2>");
                out.println("        <p>Sorry, there was an error creating your reservation. This could be due to:</p>");
                out.println("        <ul>");
                out.println("            <li>Database connection issue</li>");
                out.println("            <li>Room no longer available</li>");
                out.println("            <li>Invalid room or hotel ID</li>");
                out.println("        </ul>");
                out.println("        <p>Please try again or contact support.</p>");
                out.println("        <a href='reservations?action=new&hotelId=" + request.getParameter("hotelId") + "' class='btn'>Try Again</a>");
                out.println("    </div>");
            }
            out.println("</div>");
            printFooter(out);
            
        } catch (Exception e) {
            System.err.println("DEBUG: Exception in createReservation: " + e.getMessage());
            e.printStackTrace();
            
            printHeader(out, "Reservation Error", session);
            out.println("<div class='content-container'>");
            out.println("    <div class='error-message'>");
            out.println("        <h2>Reservation Error</h2>");
            out.println("        <p>Error: " + e.getMessage() + "</p>");
            out.println("        <p>Please check your input and try again.</p>");
            out.println("        <a href='reservations?action=new&hotelId=" + request.getParameter("hotelId") + "' class='btn'>Try Again</a>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
        }
    }
    
    // === USER-SPECIFIC METHODS ===
    
    private void listUserReservations(PrintWriter out, HttpSession session, User user) {
        printHeader(out, "My Reservations", session);
        out.println("<div class='content-container'>");
        out.println("    <h2>My Reservations</h2>");
        
        List<Reservation> reservations = reservationDAO.getReservationsByUser(user.getUserId());
        
        if (reservations.isEmpty()) {
            out.println("    <div class='no-data'>");
            out.println("        <p>You have no reservations yet.</p>");
            out.println("        <a href='hotels' class='btn'>Book a Hotel</a>");
            out.println("    </div>");
        } else {
            out.println("    <div class='table-container'>");
            out.println("    <table class='data-table'>");
            out.println("        <thead>");
            out.println("            <tr>");
            out.println("                <th>Reservation Code</th>");
            out.println("                <th>Hotel</th>");
            out.println("                <th>Check-in</th>");
            out.println("                <th>Check-out</th>");
            out.println("                <th>Status</th>");
            out.println("                <th>Amount</th>");
            out.println("                <th>Actions</th>");
            out.println("            </tr>");
            out.println("        </thead>");
            out.println("        <tbody>");
            for (Reservation reservation : reservations) {
                // FIXED: Use null-safe methods
                out.println("        <tr>");
                out.println("            <td>" + reservation.getReservationCode() + "</td>");
                out.println("            <td>Hotel #" + reservation.getHotelId() + "</td>");
                out.println("            <td>" + reservation.getCheckInDate() + "</td>");
                out.println("            <td>" + reservation.getCheckOutDate() + "</td>");
                out.println("            <td><span class='status status-" + reservation.getStatus() + "'>" + reservation.getStatus() + "</span></td>");
                out.println("            <td>$" + String.format("%.2f", reservation.getFinalAmount()) + "</td>");
                out.println("            <td class='actions'>");
                out.println("                <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn-view'>View</a>");
                if ("on process".equals(reservation.getStatus()) || "reserved".equals(reservation.getStatus())) {
                    out.println("                <a href='reservations?action=cancel&id=" + reservation.getReservationId() + "' class='btn-cancel' onclick='return confirm(\"Are you sure you want to cancel this reservation?\")'>Cancel</a>");
                }
                out.println("            </td>");
                out.println("        </tr>");
            }
            out.println("        </tbody>");
            out.println("    </table>");
            out.println("    </div>");
        }
        out.println("</div>");
        printFooter(out);
    }
    
    // === ADMIN-SPECIFIC METHODS ===
    
    private void manageReservations(PrintWriter out, HttpServletRequest request, HttpSession session, User user) {
        List<Reservation> reservations = reservationDAO.getAllReservations();
        
        printHeader(out, "Manage Reservations", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='page-header'>");
        out.println("        <h2>All Reservations</h2>");
        out.println("        <p>Manage all system reservations</p>");
        out.println("    </div>");
        
        // FIXED: Add hotel manager specific filtering
        if ("hotel_manager".equals(user.getUserType()) && user.getHotelId() != null) {
            out.println("    <div class='filter-info'>");
            out.println("        <p>Showing reservations for your hotel only.</p>");
            out.println("    </div>");
        }
        
        // Reservation Statistics
        out.println("    <div class='stats-grid'>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>📋</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Total Reservations</h3>");
        out.println("                <p class='stat-number'>" + reservations.size() + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>⏳</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Pending</h3>");
        out.println("                <p class='stat-number'>" + getPendingCount(reservations) + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>✅</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Confirmed</h3>");
        out.println("                <p class='stat-number'>" + getConfirmedCount(reservations) + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>❌</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Cancelled</h3>");
        out.println("                <p class='stat-number'>" + getCancelledCount(reservations) + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        
        // Reservations Table
        out.println("    <div class='table-container'>");
        out.println("        <table class='data-table'>");
        out.println("            <thead>");
        out.println("                <tr>");
        out.println("                    <th>Reservation Code</th>");
        out.println("                    <th>Customer</th>");
        out.println("                    <th>Hotel</th>");
        out.println("                    <th>Check-in</th>");
        out.println("                    <th>Check-out</th>");
        out.println("                    <th>Amount</th>");
        out.println("                    <th>Status</th>");
        out.println("                    <th>Payment</th>");
        out.println("                    <th>Actions</th>");
        out.println("                </tr>");
        out.println("            </thead>");
        out.println("            <tbody>");
        
        if (reservations.isEmpty()) {
            out.println("            <tr>");
            out.println("                <td colspan='9' class='no-data'>No reservations found</td>");
            out.println("            </tr>");
        } else {
            for (Reservation reservation : reservations) {
                // FIXED: Hotel manager can only see their hotel's reservations
                if ("hotel_manager".equals(user.getUserType()) && user.getHotelId() != null && 
                    reservation.getHotelId() != user.getHotelId()) {
                    continue;
                }
                
                out.println("            <tr>");
                out.println("                <td>" + reservation.getReservationCode() + "</td>");
                out.println("                <td>" + escapeHtml(reservation.getCustomerFirstName() + " " + reservation.getCustomerLastName()) + "</td>");
                out.println("                <td>Hotel #" + reservation.getHotelId() + "</td>");
                out.println("                <td>" + reservation.getCheckInDate() + "</td>");
                out.println("                <td>" + reservation.getCheckOutDate() + "</td>");
                out.println("                <td>$" + String.format("%.2f", reservation.getFinalAmount()) + "</td>");
                out.println("                <td><span class='status status-" + reservation.getStatus() + "'>" + reservation.getStatus() + "</span></td>");
                out.println("                <td><span class='status status-" + reservation.getPaymentStatus() + "'>" + reservation.getPaymentStatus() + "</span></td>");
                out.println("                <td class='actions'>");
                out.println("                    <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn-view'>View</a>");
                if (!"free".equals(reservation.getStatus())) {
                    out.println("                    <a href='reservations?action=cancel&id=" + reservation.getReservationId() + "' class='btn-cancel' onclick='return confirm(\"Are you sure you want to cancel this reservation?\")'>Cancel</a>");
                }
                out.println("                </td>");
                out.println("            </tr>");
            }
        }
        
        out.println("            </tbody>");
        out.println("        </table>");
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    // === SHARED METHODS ===
    
    private void viewReservation(PrintWriter out, HttpServletRequest request, HttpSession session, User user) {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            out.println("<div class='error-message'>Reservation ID is required</div>");
            return;
        }
        
        try {
            int reservationId = Integer.parseInt(idParam);
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            
            // Check permissions: user can only view their own reservations unless admin/staff
            if (reservation == null) {
                out.println("<div class='error-message'>Reservation not found</div>");
                return;
            }
            
            boolean isAdmin = "admin".equals(user.getUserType());
            boolean isStaff = "hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType());
            
            // FIXED: Hotel managers can only view reservations for their hotel
            if (isStaff && user.getHotelId() != null && reservation.getHotelId() != user.getHotelId()) {
                out.println("<div class='error-message'>Access denied. You can only view reservations for your hotel.</div>");
                return;
            }
            
            if (!isAdmin && !isStaff && reservation.getUserId() != user.getUserId()) {
                out.println("<div class='error-message'>Access denied. You can only view your own reservations.</div>");
                return;
            }
            
            printHeader(out, "Reservation Details", session);
            out.println("<div class='content-container'>");
            out.println("    <h2>Reservation Details</h2>");
            
            out.println("    <div class='reservation-details'>");
            out.println("        <div class='detail-group'>");
            out.println("            <h3>Reservation Information</h3>");
            out.println("            <p><strong>Reservation Code:</strong> " + reservation.getReservationCode() + "</p>");
            out.println("            <p><strong>Status:</strong> <span class='status status-" + reservation.getStatus() + "'>" + reservation.getStatus() + "</span></p>");
            out.println("            <p><strong>Payment Status:</strong> <span class='status status-" + reservation.getPaymentStatus() + "'>" + reservation.getPaymentStatus() + "</span></p>");
            out.println("            <p><strong>Created:</strong> " + reservation.getCreatedAt() + "</p>");
            out.println("        </div>");
            out.println("        <div class='detail-group'>");
            out.println("            <h3>Guest Information</h3>");
            out.println("            <p><strong>Name:</strong> " + escapeHtml(reservation.getCustomerFirstName() + " " + reservation.getCustomerLastName()) + "</p>");
            out.println("            <p><strong>Phone:</strong> " + escapeHtml(reservation.getCustomerPhone()) + "</p>");
            out.println("            <p><strong>Email:</strong> " + escapeHtml(reservation.getCustomerEmail()) + "</p>");
            if (reservation.getCustomerAddress() != null && !reservation.getCustomerAddress().isEmpty()) {
                out.println("            <p><strong>Address:</strong> " + escapeHtml(reservation.getCustomerAddress()) + "</p>");
            }
            if (isAdmin || isStaff) {
                out.println("            <p><strong>User ID:</strong> " + reservation.getUserId() + "</p>");
            }
            out.println("        </div>");
            out.println("        <div class='detail-group'>");
            out.println("            <h3>Stay Information</h3>");
            out.println("            <p><strong>Hotel:</strong> Hotel #" + reservation.getHotelId() + "</p>");
            out.println("            <p><strong>Room:</strong> Room #" + reservation.getRoomId() + "</p>");
            out.println("            <p><strong>Check-in:</strong> " + reservation.getCheckInDate() + "</p>");
            out.println("            <p><strong>Check-out:</strong> " + reservation.getCheckOutDate() + "</p>");
            out.println("            <p><strong>Guests:</strong> " + reservation.getNumberOfGuests() + "</p>");
            out.println("            <p><strong>Nights:</strong> " + reservation.getNumberOfNights() + "</p>");
            out.println("        </div>");
            out.println("        <div class='detail-group'>");
            out.println("            <h3>Payment Information</h3>");
            out.println("            <p><strong>Room Price:</strong> $" + String.format("%.2f", reservation.getRoomPrice()) + "/night</p>");
            out.println("            <p><strong>Total Amount:</strong> $" + String.format("%.2f", reservation.getTotalAmount()) + "</p>");
            out.println("            <p><strong>Final Amount:</strong> $" + String.format("%.2f", reservation.getFinalAmount()) + "</p>");
            out.println("            <p><strong>Amount Paid:</strong> $" + String.format("%.2f", reservation.getAmountPaid()) + "</p>");
            out.println("            <p><strong>Payment Method:</strong> " + (reservation.getPaymentMethod() != null ? reservation.getPaymentMethod() : "Not specified") + "</p>");
            out.println("        </div>");
            if (reservation.getSpecialRequests() != null && !reservation.getSpecialRequests().isEmpty()) {
                out.println("        <div class='detail-group'>");
                out.println("            <h3>Special Requests</h3>");
                out.println("            <p>" + escapeHtml(reservation.getSpecialRequests()) + "</p>");
                out.println("        </div>");
            }
            out.println("        <div class='action-buttons'>");
            if (isAdmin || isStaff) {
                out.println("            <a href='reservations?action=manage' class='btn btn-secondary'>Back to All Reservations</a>");
            } else {
                out.println("            <a href='reservations' class='btn btn-secondary'>Back to My Reservations</a>");
            }
            if ("on process".equals(reservation.getStatus())) {
                out.println("            <a href='payment?reservationId=" + reservation.getReservationId() + "' class='btn'>Make Payment</a>");
            }
            if (("on process".equals(reservation.getStatus()) || "reserved".equals(reservation.getStatus())) && 
                (!isAdmin || reservation.getUserId() == user.getUserId())) {
                out.println("            <a href='reservations?action=cancel&id=" + reservation.getReservationId() + "' class='btn btn-danger' onclick='return confirm(\"Are you sure you want to cancel this reservation?\")'>Cancel Reservation</a>");
            }
            out.println("        </div>");
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            out.println("<div class='error-message'>Invalid Reservation ID</div>");
        }
    }
    
    private void cancelReservation(PrintWriter out, HttpServletRequest request, HttpServletResponse response,
                                 HttpSession session, User user) throws IOException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.isEmpty()) {
            out.println("<div class='error-message'>Reservation ID is required</div>");
            return;
        }
        
        try {
            int reservationId = Integer.parseInt(idParam);
            Reservation reservation = reservationDAO.getReservationById(reservationId);
            
            // Check permissions
            if (reservation == null) {
                out.println("<div class='error-message'>Reservation not found.</div>");
                return;
            }
            
            boolean isAdmin = "admin".equals(user.getUserType());
            boolean isStaff = "hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType());
            
            // FIXED: Hotel managers can only cancel reservations for their hotel
            if (isStaff && user.getHotelId() != null && reservation.getHotelId() != user.getHotelId()) {
                out.println("<div class='error-message'>Access denied. You can only cancel reservations for your hotel.</div>");
                return;
            }
            
            if (!isAdmin && !isStaff && reservation.getUserId() != user.getUserId()) {
                out.println("<div class='error-message'>Access denied. You can only cancel your own reservations.</div>");
                return;
            }
            
            String reason = isAdmin ? "Cancelled by administrator" : 
                          isStaff ? "Cancelled by staff" : "Cancelled by user";
            boolean success = reservationDAO.cancelReservation(reservationId, reason);
            
            printHeader(out, "Cancel Reservation", session);
            out.println("<div class='content-container'>");
            if (success) {
                out.println("    <div class='success-message'>");
                out.println("        <h2>Reservation Cancelled</h2>");
                out.println("        <p>The reservation has been successfully cancelled.</p>");
                out.println("    </div>");
            } else {
                out.println("    <div class='error-message'>");
                out.println("        <h2>Cancellation Failed</h2>");
                out.println("        <p>Sorry, there was an error cancelling the reservation.</p>");
                out.println("    </div>");
            }
            
            if (isAdmin || isStaff) {
                out.println("    <a href='reservations?action=manage' class='btn'>Back to All Reservations</a>");
            } else {
                out.println("    <a href='reservations' class='btn'>Back to My Reservations</a>");
            }
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            out.println("<div class='error-message'>Invalid Reservation ID</div>");
        }
    }
    
    // === HELPER METHODS ===
    
    private int getPendingCount(List<Reservation> reservations) {
        return (int) reservations.stream()
                .filter(r -> "on process".equals(r.getStatus()))
                .count();
    }
    
    private int getConfirmedCount(List<Reservation> reservations) {
        return (int) reservations.stream()
                .filter(r -> "reserved".equals(r.getStatus()))
                .count();
    }
    
    private int getCancelledCount(List<Reservation> reservations) {
        return (int) reservations.stream()
                .filter(r -> "free".equals(r.getStatus()))
                .count();
    }
    
    // FIXED: Remove duplicate escapeHtml method (should inherit from BaseServlet)
    
    private void testDatabase(PrintWriter out, HttpSession session) {
        printHeader(out, "Database Test", session);
        out.println("<div class='content-container'>");
        out.println("<h2>Database Connection Test</h2>");
        
        try {
            // Test basic connection
            java.sql.Connection conn = com.util.DatabaseConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                out.println("<p class='success-text'>✅ Database connection successful</p>");
                
                // Test if tables exist
                java.sql.DatabaseMetaData meta = conn.getMetaData();
                java.sql.ResultSet tables = meta.getTables(null, null, "reservations", null);
                if (tables.next()) {
                    out.println("<p class='success-text'>✅ Reservations table exists</p>");
                } else {
                    out.println("<p class='error-text'>❌ Reservations table NOT found</p>");
                }
                tables.close();
                
                // Test if we can insert
                String testSQL = "INSERT INTO reservations (reservation_code, user_id, customer_first_name, " +
                               "customer_last_name, customer_phone, customer_email, hotel_id, room_id, " +
                               "check_in_date, check_out_date, number_of_guests, room_price, total_amount, " +
                               "final_amount, status, payment_status) VALUES (?, 1, 'Test', 'User', '123', " +
                               "'test@test.com', 1, 1, CURDATE(), CURDATE(), 1, 100, 100, 100, 'on process', 'pending')";
                
                try (java.sql.PreparedStatement stmt = conn.prepareStatement(testSQL)) {
                    stmt.setString(1, "TEST" + System.currentTimeMillis());
                    int rows = stmt.executeUpdate();
                    out.println("<p class='success-text'>✅ Test insert successful: " + rows + " rows affected</p>");
                } catch (Exception e) {
                    out.println("<p class='error-text'>❌ Test insert failed: " + e.getMessage() + "</p>");
                }
                
                conn.close();
            } else {
                out.println("<p class='error-text'>❌ Database connection failed</p>");
            }
        } catch (Exception e) {
            out.println("<p class='error-text'>❌ Database error: " + e.getMessage() + "</p>");
        }
        
        out.println("</div>");
        printFooter(out);
    }
}