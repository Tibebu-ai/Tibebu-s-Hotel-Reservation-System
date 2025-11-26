package com.servlet;

import com.dao.ReservationDAO;
import com.dao.RoomDAO;
import com.dao.HotelDAO;
import com.dao.UserDAO;
import com.model.Reservation;
import com.model.Room;
import com.model.Hotel;
import com.model.User;
import com.util.DatabaseConnection;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/debug")
public class DebugServlet extends BaseServlet {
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
        
        printHeader(out, "Debug Information", session);
        out.println("<div class='content-container'>");
        out.println("<h2>System Debug Information</h2>");
        
        // Test Database Connection
        out.println("<h3>1. Database Connection Test</h3>");
        try {
            Connection conn = DatabaseConnection.getConnection();
            if (conn != null && !conn.isClosed()) {
                out.println("<p style='color: green;'>✅ Database connection successful</p>");
                
                // Show database info
                DatabaseMetaData meta = conn.getMetaData();
                out.println("<p><strong>Database:</strong> " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion() + "</p>");
                out.println("<p><strong>URL:</strong> " + meta.getURL() + "</p>");
                
                // Check if reservations table exists
                ResultSet tables = meta.getTables(null, null, "reservations", null);
                if (tables.next()) {
                    out.println("<p style='color: green;'>✅ Reservations table exists</p>");
                } else {
                    out.println("<p style='color: red;'>❌ Reservations table NOT found</p>");
                }
                tables.close();
                
                conn.close();
            } else {
                out.println("<p style='color: red;'>❌ Database connection failed</p>");
            }
        } catch (Exception e) {
            out.println("<p style='color: red;'>❌ Database error: " + e.getMessage() + "</p>");
        }
        
        // Test DAO Operations
        out.println("<h3>2. DAO Operations Test</h3>");
        
        // Test HotelDAO
        out.println("<h4>HotelDAO Test:</h4>");
        try {
            HotelDAO hotelDAO = new HotelDAO();
            List<Hotel> hotels = hotelDAO.getAllHotels();
            out.println("<p>Total hotels: " + hotels.size() + "</p>");
            if (!hotels.isEmpty()) {
                out.println("<p>Sample hotel: " + hotels.get(0).getHotelName() + " (ID: " + hotels.get(0).getHotelId() + ")</p>");
            }
        } catch (Exception e) {
            out.println("<p style='color: red;'>HotelDAO error: " + e.getMessage() + "</p>");
        }
        
        // Test RoomDAO
        out.println("<h4>RoomDAO Test:</h4>");
        try {
            RoomDAO roomDAO = new RoomDAO();
            List<Room> rooms = roomDAO.getAllRooms();
            out.println("<p>Total rooms: " + rooms.size() + "</p>");
            if (!rooms.isEmpty()) {
                out.println("<p>Sample room: #" + rooms.get(0).getRoomNumber() + " (ID: " + rooms.get(0).getRoomId() + ")</p>");
                
                // Test available rooms
                if (!rooms.isEmpty()) {
                    List<Room> availableRooms = roomDAO.getAvailableRoomsByHotel(rooms.get(0).getHotelId());
                    out.println("<p>Available rooms for hotel " + rooms.get(0).getHotelId() + ": " + availableRooms.size() + "</p>");
                }
            }
        } catch (Exception e) {
            out.println("<p style='color: red;'>RoomDAO error: " + e.getMessage() + "</p>");
        }
        
        // Test ReservationDAO
        out.println("<h4>ReservationDAO Test:</h4>");
        try {
            ReservationDAO reservationDAO = new ReservationDAO();
            List<Reservation> reservations = reservationDAO.getAllReservations();
            out.println("<p>Total reservations: " + reservations.size() + "</p>");
            
            // Test creating a sample reservation
            out.println("<h4>Reservation Creation Test:</h4>");
            Reservation testReservation = new Reservation();
            testReservation.setUserId(user.getUserId());
            testReservation.setCustomerFirstName("Test");
            testReservation.setCustomerLastName("User");
            testReservation.setCustomerPhone("1234567890");
            testReservation.setCustomerEmail("test@example.com");
            testReservation.setHotelId(1); // Assuming hotel ID 1 exists
            testReservation.setRoomId(1);   // Assuming room ID 1 exists
            testReservation.setNumberOfGuests(2);
            testReservation.setStatus("pending");
            testReservation.setPaymentStatus("pending");
            
            out.println("<p>Test reservation object created successfully</p>");
            
        } catch (Exception e) {
            out.println("<p style='color: red;'>ReservationDAO error: " + e.getMessage() + "</p>");
        }
        
        // Session Information
        out.println("<h3>3. Session Information</h3>");
        out.println("<p><strong>User ID:</strong> " + user.getUserId() + "</p>");
        out.println("<p><strong>User Name:</strong> " + user.getFirstName() + " " + user.getLastName() + "</p>");
        out.println("<p><strong>User Type:</strong> " + user.getUserType() + "</p>");
        out.println("<p><strong>Session ID:</strong> " + session.getId() + "</p>");
        
        out.println("</div>");
        printFooter(out);
    }
}