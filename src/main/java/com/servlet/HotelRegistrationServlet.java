package com.servlet;

import com.dao.HotelDAO;
import com.model.Hotel;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Time;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/register-hotel")
public class HotelRegistrationServlet extends BaseServlet {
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
        
        // Check if user is logged in and is admin/hotel_manager
        User user = (User) session.getAttribute("user");
        if (user == null || (!user.getUserType().equals("admin") && !user.getUserType().equals("hotel_manager"))) {
            response.sendRedirect("login");
            return;
        }
        
        String method = request.getMethod();
        
        if ("GET".equals(method)) {
            showRegistrationForm(out, session, request);
        } else if ("POST".equals(method)) {
            processRegistration(request, response, session, user);
        }
    }
    
    private void showRegistrationForm(PrintWriter out, HttpSession session, HttpServletRequest request) {
        printHeader(out, "Register Hotel", session);
        out.println("<div class='content-container'>");
        printPageHeader(out, "Register New Hotel", "Add a new hotel to the system");
        
        // Display messages
        String error = (String) session.getAttribute("error");
        String message = (String) session.getAttribute("message");
        
        if (error != null) {
            printErrorMessage(out, error);
            session.removeAttribute("error");
        }
        if (message != null) {
            printSuccessMessage(out, message);
            session.removeAttribute("message");
        }
        
        out.println("    <div class='data-section'>");
        out.println("        <form method='post' action='register-hotel'>");
        
        out.println("            <div class='form-group'>");
        out.println("                <label for='hotelName' class='required-field'>Hotel Name</label>");
        out.println("                <input type='text' id='hotelName' name='hotelName' required>");
        out.println("            </div>");
        
        out.println("            <div class='form-group'>");
        out.println("                <label for='location' class='required-field'>Location</label>");
        out.println("                <input type='text' id='location' name='location' required>");
        out.println("            </div>");
        
        out.println("            <div class='form-group'>");
        out.println("                <label for='googleMapLink'>Google Map Link</label>");
        out.println("                <input type='url' id='googleMapLink' name='googleMapLink' placeholder='https://maps.google.com/...'>");
        out.println("            </div>");
        
        out.println("            <div class='form-group'>");
        out.println("                <label for='rating'>Initial Rating</label>");
        out.println("                <input type='number' id='rating' name='rating' step='0.1' min='0' max='5' value='4.0'>");
        out.println("            </div>");
        
        out.println("            <div class='form-group'>");
        out.println("                <label for='description'>Description</label>");
        out.println("                <textarea id='description' name='description' rows='4' placeholder='Describe your hotel...'></textarea>");
        out.println("            </div>");
        
        out.println("            <div class='form-row'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='contactPhone' class='required-field'>Contact Phone</label>");
        out.println("                    <input type='tel' id='contactPhone' name='contactPhone' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='contactEmail' class='required-field'>Contact Email</label>");
        out.println("                    <input type='email' id='contactEmail' name='contactEmail' required>");
        out.println("                </div>");
        out.println("            </div>");
        
        out.println("            <div class='form-group'>");
        out.println("                <label for='amenities'>Amenities</label>");
        out.println("                <textarea id='amenities' name='amenities' rows='3' placeholder='WiFi, Parking, Pool, Restaurant, Spa, Gym...'></textarea>");
        out.println("            </div>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='images'>Hotel Images</label>");
        out.println("                <input type='file' id='images' name='images' multiple accept='image/*'>");
        out.println("                <small>You can upload images later in the edit section</small>");
        out.println("            </div>");
        out.println("            <div class='form-row'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='checkInTime'>Check-in Time</label>");
        out.println("                    <input type='time' id='checkInTime' name='checkInTime' value='14:00'>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='checkOutTime'>Check-out Time</label>");
        out.println("                    <input type='time' id='checkOutTime' name='checkOutTime' value='12:00'>");
        out.println("                </div>");
        out.println("            </div>");
        
        out.println("            <div class='action-buttons'>");
        out.println("                <button type='submit' class='btn btn-success'><i class='fas fa-hotel'></i> Register Hotel</button>");
        out.println("                <a href='hotel-management' class='btn btn-secondary'><i class='fas fa-times'></i> Cancel</a>");
        out.println("            </div>");
        
        out.println("        </form>");
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void processRegistration(HttpServletRequest request, HttpServletResponse response, 
                                   HttpSession session, User user) throws IOException {
        try {
            // Validate required fields
            String hotelName = request.getParameter("hotelName");
            String location = request.getParameter("location");
            String contactPhone = request.getParameter("contactPhone");
            String contactEmail = request.getParameter("contactEmail");
            
            if (hotelName == null || hotelName.trim().isEmpty() ||
                location == null || location.trim().isEmpty() ||
                contactPhone == null || contactPhone.trim().isEmpty() ||
                contactEmail == null || contactEmail.trim().isEmpty()) {
                session.setAttribute("error", "Please fill in all required fields.");
                response.sendRedirect("register-hotel");
                return;
            }
            
            // Check if hotel name already exists
            if (hotelDAO.isHotelNameExists(hotelName)) {
                session.setAttribute("error", "A hotel with this name already exists. Please choose a different name.");
                response.sendRedirect("register-hotel");
                return;
            }
            
            Hotel hotel = new Hotel();
            hotel.setOwnerId(user.getUserId());
            hotel.setHotelName(hotelName.trim());
            hotel.setLocation(location.trim());
            hotel.setGoogleMapLink(request.getParameter("googleMapLink"));
            hotel.setRating(Double.parseDouble(request.getParameter("rating")));
            hotel.setDescription(request.getParameter("description"));
            hotel.setContactPhone(contactPhone.trim());
            hotel.setContactEmail(contactEmail.trim());
            hotel.setAmenities(request.getParameter("amenities"));
            
            // Set times
            String checkInTime = request.getParameter("checkInTime");
            String checkOutTime = request.getParameter("checkOutTime");
            hotel.setCheckInTime(Time.valueOf((checkInTime != null && !checkInTime.isEmpty() ? checkInTime : "14:00") + ":00"));
            hotel.setCheckOutTime(Time.valueOf((checkOutTime != null && !checkOutTime.isEmpty() ? checkOutTime : "12:00") + ":00"));
            
            hotel.setActive(true);
            
            boolean success = hotelDAO.createHotel(hotel);
            
            if (success) {
                session.setAttribute("message", "Hotel '" + hotelName + "' registered successfully!");
                response.sendRedirect("hotel-management");
            } else {
                session.setAttribute("error", "Failed to register hotel. Please try again.");
                response.sendRedirect("register-hotel");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            session.setAttribute("error", "Error registering hotel: " + e.getMessage());
            response.sendRedirect("register-hotel");
        }
    }
}