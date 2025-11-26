package com.servlet;

import com.dao.HotelDAO;
import com.dao.RoomDAO;
import com.model.Hotel;
import com.model.User;
import com.model.Room;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/hotels")
public class HotelServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private HotelDAO hotelDAO;
    private RoomDAO roomDAO;
    
    public void init() throws ServletException {
        hotelDAO = new HotelDAO();
        roomDAO = new RoomDAO();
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
        
        if ("view".equals(action)) {
            viewHotel(out, request, session, user);
        } else if ("search".equals(action)) {
            searchHotels(out, request, session, user);
        } else {
            listHotels(out, session, user);
        }
    }
    
    private void listHotels(PrintWriter out, HttpSession session, User user) {
        printHeader(out, "Hotels", session);
        out.println("<div class='content-container'>");
        
        List<Hotel> hotels;
        String pageTitle;
        String pageDescription;
        
        // FIXED: Filter hotels based on user role
        if ("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType())) {
            // Staff users should only see their assigned hotel
            if (user.getHotelId() == null) {
                out.println("    <div class='error-message'>");
                out.println("        <h3>No Hotel Assigned</h3>");
                out.println("        <p>Your account is not assigned to any hotel. Please contact administrator.</p>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            Hotel assignedHotel = hotelDAO.getHotelById(user.getHotelId());
            if (assignedHotel == null) {
                out.println("    <div class='error-message'>");
                out.println("        <h3>Hotel Not Found</h3>");
                out.println("        <p>Your assigned hotel could not be found. Please contact administrator.</p>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            hotels = List.of(assignedHotel);
            pageTitle = "My Hotel";
            pageDescription = "Manage your assigned hotel";
            
        } else if ("admin".equals(user.getUserType())) {
            // Admin can see all hotels
            hotels = hotelDAO.getAllHotels();
            pageTitle = "All Hotels";
            pageDescription = "Manage all hotels in the system";
            
        } else {
            // Regular customers see all active hotels
            hotels = hotelDAO.getAllHotels();
            pageTitle = "Available Hotels";
            pageDescription = "Browse and book from our hotels";
        }
        
        out.println("    <h2>" + pageTitle + "</h2>");
        out.println("    <p class='page-description'>" + pageDescription + "</p>");
        
        // Only show search for customers and admin (not for staff viewing their single hotel)
        if (!"hotel_manager".equals(user.getUserType()) && !"receptionist".equals(user.getUserType())) {
            out.println("    <div class='search-form'>");
            out.println("        <form method='post' action='hotels?action=search'>");
            out.println("            <input type='text' name='searchKey' placeholder='Search by hotel name or location'>");
            out.println("            <button type='submit' class='btn btn-primary'>Search</button>");
            out.println("        </form>");
            out.println("    </div>");
        }
        
        if (hotels.isEmpty()) {
            out.println("    <div class='no-data'>");
            if ("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType())) {
                out.println("        <p>No hotel assigned to your account.</p>");
            } else {
                out.println("        <p>No hotels found.</p>");
            }
            out.println("    </div>");
        } else {
            out.println("    <div class='hotel-grid'>");
            for (Hotel hotel : hotels) {
                // FIXED: Use null-safe methods for hotel data
                out.println("    <div class='hotel-card'>");
                out.println("        <div class='hotel-header'>");
                out.println("            <h3>" + escapeHtml(hotel.getHotelName()) + "</h3>");
                // Show assigned badge for staff users
                if (("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType())) && 
                    user.getHotelId() != null && user.getHotelId() == hotel.getHotelId()) {
                    out.println("            <span class='assigned-badge'>Your Hotel</span>");
                }
                out.println("        </div>");
                out.println("        <div class='hotel-details'>");
                out.println("            <p><strong>Location:</strong> " + escapeHtml(hotel.getLocation()) + "</p>");
                out.println("            <p><strong>Rating:</strong> " + hotel.getRating() + " ★</p>");
                out.println("            <p><strong>Phone:</strong> " + escapeHtml(hotel.getContactPhone()) + "</p>");
                if (hotel.getDescription() != null && !hotel.getDescription().isEmpty()) {
                    out.println("            <p class='hotel-description'>" + 
                               escapeHtml(hotel.getDescription().length() > 150 ? 
                                       hotel.getDescription().substring(0, 150) + "..." : 
                                       hotel.getDescription()) + "</p>");
                }
                out.println("        </div>");
                
                // FIXED: Use safe method to check room availability
                List<Room> availableRooms = roomDAO.getAvailableRoomsByHotelSafe(hotel.getHotelId());
                
                out.println("        <div class='availability-info'>");
                if (availableRooms.isEmpty()) {
                    out.println("            <p class='no-rooms'><i class='fas fa-times-circle'></i> No rooms available</p>");
                } else {
                    out.println("            <p class='rooms-available'><i class='fas fa-check-circle'></i> " + 
                               availableRooms.size() + " room" + (availableRooms.size() > 1 ? "s" : "") + " available</p>");
                }
                out.println("        </div>");
                
                out.println("        <div class='hotel-actions'>");
                out.println("            <a href='hotels?action=view&id=" + hotel.getHotelId() + "' class='btn btn-secondary'>");
                out.println("                <i class='fas fa-info-circle'></i> View Details");
                out.println("            </a>");
                if (!availableRooms.isEmpty()) {
                    out.println("            <a href='reservations?action=new&hotelId=" + hotel.getHotelId() + "' class='btn btn-primary'>");
                    out.println("                <i class='fas fa-calendar-plus'></i> Book Now");
                    out.println("            </a>");
                }
                // FIXED: CORRECTED URL for Manage Rooms - removed ../ prefix
                if (("admin".equals(user.getUserType()) || 
                     ("hotel_manager".equals(user.getUserType()) && user.getHotelId() != null && user.getHotelId() == hotel.getHotelId()))) {
                    out.println("            <a href='admin/rooms?hotelId=" + hotel.getHotelId() + "' class='btn btn-warning'>");
                    out.println("                <i class='fas fa-cog'></i> Manage Rooms");
                    out.println("            </a>");
                }
                out.println("        </div>");
                out.println("    </div>");
            }
            out.println("    </div>");
        }
        out.println("</div>");
        printFooter(out);
    }
    
    private void searchHotels(PrintWriter out, HttpServletRequest request, HttpSession session, User user) {
        String searchKey = request.getParameter("searchKey");
        if (searchKey == null || searchKey.trim().isEmpty()) {
            out.println("<div class='error-message'>Please enter a search term.</div>");
            return;
        }
        
        printHeader(out, "Search Results", session);
        out.println("<div class='content-container'>");
        out.println("    <h2>Search Results for: " + escapeHtml(searchKey) + "</h2>");
        
        List<Hotel> hotels;
        
        // FIXED: Apply role-based filtering for search results too
        if ("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType())) {
            // Staff users can only search within their assigned hotel
            if (user.getHotelId() == null) {
                out.println("    <div class='error-message'>");
                out.println("        <p>No hotel assigned to your account.</p>");
                out.println("    </div>");
                out.println("    <a href='hotels' class='btn btn-secondary'>Back to Hotels</a>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            Hotel assignedHotel = hotelDAO.getHotelById(user.getHotelId());
            if (assignedHotel != null && 
                (assignedHotel.getHotelName().toLowerCase().contains(searchKey.toLowerCase()) ||
                 assignedHotel.getLocation().toLowerCase().contains(searchKey.toLowerCase()))) {
                hotels = List.of(assignedHotel);
            } else {
                hotels = List.of(); // No results if search doesn't match assigned hotel
            }
            
        } else {
            // Admin and customers can search all hotels
            hotels = hotelDAO.searchHotels(searchKey);
        }
        
        if (hotels.isEmpty()) {
            out.println("    <div class='no-data'>");
            out.println("        <p>No hotels found matching your search.</p>");
            out.println("        <a href='hotels' class='btn btn-secondary'>Back to All Hotels</a>");
            out.println("    </div>");
        } else {
            out.println("    <div class='hotel-grid'>");
            for (Hotel hotel : hotels) {
                // FIXED: Use null-safe methods for hotel data
                out.println("    <div class='hotel-card'>");
                out.println("        <div class='hotel-header'>");
                out.println("            <h3>" + escapeHtml(hotel.getHotelName()) + "</h3>");
                // Show assigned badge for staff users
                if (("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType())) && 
                    user.getHotelId() != null && user.getHotelId() == hotel.getHotelId()) {
                    out.println("            <span class='assigned-badge'>Your Hotel</span>");
                }
                out.println("        </div>");
                out.println("        <div class='hotel-details'>");
                out.println("            <p><strong>Location:</strong> " + escapeHtml(hotel.getLocation()) + "</p>");
                out.println("            <p><strong>Rating:</strong> " + hotel.getRating() + " ★</p>");
                out.println("            <p><strong>Phone:</strong> " + escapeHtml(hotel.getContactPhone()) + "</p>");
                if (hotel.getDescription() != null && !hotel.getDescription().isEmpty()) {
                    out.println("            <p class='hotel-description'>" + 
                               escapeHtml(hotel.getDescription().length() > 150 ? 
                                       hotel.getDescription().substring(0, 150) + "..." : 
                                       hotel.getDescription()) + "</p>");
                }
                out.println("        </div>");
                
                // FIXED: Use safe method to check room availability
                List<Room> availableRooms = roomDAO.getAvailableRoomsByHotelSafe(hotel.getHotelId());
                
                out.println("        <div class='availability-info'>");
                if (availableRooms.isEmpty()) {
                    out.println("            <p class='no-rooms'><i class='fas fa-times-circle'></i> No rooms available</p>");
                } else {
                    out.println("            <p class='rooms-available'><i class='fas fa-check-circle'></i> " + 
                               availableRooms.size() + " room" + (availableRooms.size() > 1 ? "s" : "") + " available</p>");
                }
                out.println("        </div>");
                
                out.println("        <div class='hotel-actions'>");
                out.println("            <a href='hotels?action=view&id=" + hotel.getHotelId() + "' class='btn btn-secondary'>");
                out.println("                <i class='fas fa-info-circle'></i> View Details");
                out.println("            </a>");
                if (!availableRooms.isEmpty()) {
                    out.println("            <a href='reservations?action=new&hotelId=" + hotel.getHotelId() + "' class='btn btn-primary'>");
                    out.println("                <i class='fas fa-calendar-plus'></i> Book Now");
                    out.println("            </a>");
                }
                out.println("        </div>");
                out.println("    </div>");
            }
            out.println("    </div>");
            out.println("    <a href='hotels' class='btn btn-secondary'><i class='fas fa-arrow-left'></i> Back to All Hotels</a>");
        }
        out.println("</div>");
        printFooter(out);
    }
    
    private void viewHotel(PrintWriter out, HttpServletRequest request, HttpSession session, User user) {
        try {
            int hotelId = Integer.parseInt(request.getParameter("id"));
            Hotel hotel = hotelDAO.getHotelById(hotelId);
            
            if (hotel == null) {
                out.println("<div class='error-message'>Hotel not found.</div>");
                return;
            }
            
            // FIXED: STRICTER Security check for staff users - redirect to their assigned hotel if they try to access others
            if (("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType()))) {
                if (user.getHotelId() == null) {
                    out.println("<div class='error-message'>No hotel assigned to your account.</div>");
                    return;
                }
                if (user.getHotelId() != hotelId) {
                    // Instead of showing error, redirect to their assigned hotel
                    Hotel assignedHotel = hotelDAO.getHotelById(user.getHotelId());
                    if (assignedHotel != null) {
                        out.println("<script>alert('You can only access your assigned hotel. Redirecting to your hotel.'); window.location.href='hotels?action=view&id=" + user.getHotelId() + "';</script>");
                        return;
                    } else {
                        out.println("<div class='error-message'>Your assigned hotel was not found. Please contact administrator.</div>");
                        return;
                    }
                }
            }
            
            printHeader(out, hotel.getHotelName(), session);
            out.println("<div class='content-container'>");
            out.println("    <div class='hotel-detail'>");
            out.println("        <div class='hotel-header'>");
            out.println("            <h2>" + escapeHtml(hotel.getHotelName()) + "</h2>");
            // Show assigned badge for staff users
            if (("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType())) && 
                user.getHotelId() != null && user.getHotelId() == hotelId) {
                out.println("            <span class='assigned-badge'>Your Hotel</span>");
            }
            out.println("            <div class='hotel-rating'>");
            out.println("                <span class='rating-stars'>");
            for (int i = 1; i <= 5; i++) {
                if (i <= hotel.getRating()) {
                    out.println("                    <span class='star filled'>★</span>");
                } else {
                    out.println("                    <span class='star'>☆</span>");
                }
            }
            out.println("                </span>");
            out.println("                <span class='rating-text'>" + hotel.getRating() + " out of 5</span>");
            out.println("            </div>");
            out.println("        </div>");
            
            out.println("        <div class='hotel-info-grid'>");
            out.println("            <div class='info-item'>");
            out.println("                <strong><i class='fas fa-map-marker-alt'></i> Location:</strong> " + escapeHtml(hotel.getLocation()));
            out.println("            </div>");
            out.println("            <div class='info-item'>");
            out.println("                <strong><i class='fas fa-phone'></i> Contact Phone:</strong> " + escapeHtml(hotel.getContactPhone()));
            out.println("            </div>");
            out.println("            <div class='info-item'>");
            out.println("                <strong><i class='fas fa-envelope'></i> Contact Email:</strong> " + escapeHtml(hotel.getContactEmail()));
            out.println("            </div>");
            out.println("        </div>");
            
            if (hotel.getDescription() != null && !hotel.getDescription().isEmpty()) {
                out.println("        <div class='description-section'>");
                out.println("            <h3><i class='fas fa-info-circle'></i> Description</h3>");
                out.println("            <p>" + escapeHtml(hotel.getDescription()) + "</p>");
                out.println("        </div>");
            }
            
            if (hotel.getAmenities() != null && !hotel.getAmenities().isEmpty()) {
                out.println("        <div class='amenities-section'>");
                out.println("            <h3><i class='fas fa-concierge-bell'></i> Amenities</h3>");
                // FIXED: Format amenities as list if they contain commas
                String amenities = hotel.getAmenities();
                if (amenities.contains(",")) {
                    out.println("            <div class='amenities-list'>");
                    String[] amenityArray = amenities.split(",");
                    for (String amenity : amenityArray) {
                        String trimmedAmenity = amenity.trim();
                        if (!trimmedAmenity.isEmpty()) {
                            out.println("                <span class='amenity-item'><i class='fas fa-check'></i> " + escapeHtml(trimmedAmenity) + "</span>");
                        }
                    }
                    out.println("            </div>");
                } else {
                    out.println("            <p>" + escapeHtml(amenities) + "</p>");
                }
                out.println("        </div>");
            }
            
            // FIXED: Show available rooms with details
            List<Room> availableRooms = roomDAO.getAvailableRoomsByHotelSafe(hotel.getHotelId());
            
            out.println("        <div class='rooms-section'>");
            out.println("            <h3><i class='fas fa-bed'></i> Available Rooms</h3>");
            if (availableRooms.isEmpty()) {
                out.println("            <div class='no-rooms-message'>");
                out.println("                <p><i class='fas fa-info-circle'></i> Currently no rooms available for booking.</p>");
                out.println("                <p>Please check back later or contact the hotel directly.</p>");
                out.println("            </div>");
            } else {
                out.println("            <div class='available-rooms-list'>");
                for (Room room : availableRooms) {
                    out.println("            <div class='room-item'>");
                    out.println("                <div class='room-header'>");
                    out.println("                    <h4>Room " + escapeHtml(room.getRoomNumber()) + " - " + escapeHtml(room.getRoomType()) + "</h4>");
                    out.println("                    <span class='room-price'>$" + String.format("%.2f", room.getPricePerNight()) + "/night</span>");
                    out.println("                </div>");
                    out.println("                <div class='room-details'>");
                    out.println("                    <p><strong>Capacity:</strong> " + room.getCapacity() + " guest" + (room.getCapacity() > 1 ? "s" : "") + "</p>");
                    out.println("                    <p><strong>Max Guests:</strong> " + room.getMaxGuests() + "</p>");
                    out.println("                    <p><strong>Bed Type:</strong> " + escapeHtml(room.getBedType()) + "</p>");
                    out.println("                    <p><strong>Size:</strong> " + escapeHtml(room.getSize()) + "</p>");
                    if (room.getFeatures() != null && !room.getFeatures().isEmpty()) {
                        out.println("                    <p><strong>Features:</strong> " + escapeHtml(room.getFeatures()) + "</p>");
                    }
                    out.println("                </div>");
                    out.println("                <div class='room-action'>");
                    out.println("                    <a href='reservations?action=new&hotelId=" + hotel.getHotelId() + "&roomId=" + room.getRoomId() + "' class='btn btn-primary'>");
                    out.println("                        <i class='fas fa-calendar-plus'></i> Book This Room");
                    out.println("                    </a>");
                    out.println("                </div>");
                    out.println("            </div>");
                }
                out.println("            </div>");
            }
            out.println("        </div>");
            
            if (hotel.getGoogleMapLink() != null && !hotel.getGoogleMapLink().isEmpty()) {
                out.println("        <div class='map-section'>");
                out.println("            <h3><i class='fas fa-map-marked-alt'></i> Location</h3>");
                out.println("            <a href='" + escapeHtml(hotel.getGoogleMapLink()) + "' target='_blank' class='btn btn-outline'>");
                out.println("                <i class='fas fa-external-link-alt'></i> View on Google Maps");
                out.println("            </a>");
                out.println("        </div>");
            }
            
            out.println("        <div class='hotel-actions'>");
            if (!availableRooms.isEmpty()) {
                out.println("            <a href='reservations?action=new&hotelId=" + hotel.getHotelId() + "' class='btn btn-primary'>");
                out.println("                <i class='fas fa-calendar-plus'></i> Make Reservation");
                out.println("            </a>");
            }
            // FIXED: CORRECTED URL for Manage Rooms - removed ../ prefix
            if (("admin".equals(user.getUserType()) || 
                 ("hotel_manager".equals(user.getUserType()) && user.getHotelId() != null && user.getHotelId() == hotel.getHotelId()))) {
                out.println("            <a href='admin/rooms?hotelId=" + hotel.getHotelId() + "' class='btn btn-warning'>");
                out.println("                <i class='fas fa-cog'></i> Manage Rooms");
                out.println("            </a>");
            }
            if ("hotel_manager".equals(user.getUserType()) && user.getHotelId() != null && user.getHotelId() == hotel.getHotelId()) {
                out.println("            <a href='staff/maintenance' class='btn btn-info'>");
                out.println("                <i class='fas fa-tools'></i> Room Maintenance");
                out.println("            </a>");
            }
            out.println("            <a href='hotels' class='btn btn-secondary'>");
            out.println("                <i class='fas fa-arrow-left'></i> Back to Hotels");
            out.println("            </a>");
            out.println("        </div>");
            
            out.println("    </div>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            out.println("<div class='error-message'>Invalid hotel ID.</div>");
        }
    }
}