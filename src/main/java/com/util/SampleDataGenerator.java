package com.util;
import com.dao.HotelDAO;
import com.dao.ReservationDAO;
import com.dao.RoomDAO;
import com.dao.UserDAO;
import com.model.Hotel;
import com.model.Reservation;
import com.model.Room;
import com.model.User;
import java.sql.Date;
import java.util.Calendar;
public class SampleDataGenerator {
    
    public static void generateSampleData() {
        System.out.println("Generating sample data for testing...");
        
        UserDAO userDAO = new UserDAO();
        HotelDAO hotelDAO = new HotelDAO();
        RoomDAO roomDAO = new RoomDAO();
        ReservationDAO reservationDAO = new ReservationDAO();
        
        // Create sample hotels if they don't exist
        if (hotelDAO.getAllHotels().isEmpty()) {
            createSampleHotels(hotelDAO);
        }
        
        // Create sample rooms if they don't exist
        if (roomDAO.getAllRooms().isEmpty()) {
            createSampleRooms(roomDAO);
        }
        
        // Create sample users if they don't exist
        if (userDAO.getAllUsers().size() < 3) {
            createSampleUsers(userDAO);
        }
        
        System.out.println("Sample data generation completed.");
    }
    
    private static void createSampleHotels(HotelDAO hotelDAO) {
        Hotel hotel1 = new Hotel();
        hotel1.setHotelName("Gozamen Hotel");
        hotel1.setLocation("Debre Markos City Center");
        hotel1.setRating(4.5);
        hotel1.setDescription("Luxury business hotel with premium amenities");
        hotel1.setContactPhone("+251111223301");
        hotel1.setContactEmail("info@gozamen.com");
        
        Hotel hotel2 = new Hotel();
        hotel2.setHotelName("Abima Hotel");
        hotel2.setLocation("Near DMU");
        hotel2.setRating(4.3);
        hotel2.setDescription("Modern hotel with conference facilities");
        hotel2.setContactPhone("+251111223302");
        hotel2.setContactEmail("info@abima.com");
        
        // These would be saved to database in a real implementation
        System.out.println("Sample hotels created: Gozamen Hotel, Abima Hotel");
    }
    
    private static void createSampleRooms(RoomDAO roomDAO) {
        // Sample rooms for hotel 1
        for (int i = 1; i <= 10; i++) {
            Room room = new Room();
            room.setHotelId(1);
            room.setRoomNumber("10" + i);
            room.setRoomType(i % 3 == 0 ? "Suite" : (i % 2 == 0 ? "Double" : "Single"));
            room.setPricePerNight(i % 3 == 0 ? 2500.00 : (i % 2 == 0 ? 1200.00 : 850.00));
            room.setCapacity(i % 3 == 0 ? 3 : (i % 2 == 0 ? 2 : 1));
            room.setBedType(i % 3 == 0 ? "King Bed" : (i % 2 == 0 ? "Queen Bed" : "Single Bed"));
            room.setStatus("free");
            room.setFeatures("Free WiFi, Air Conditioning, TV" + (i % 3 == 0 ? ", Living Room, Balcony" : ""));
            
            // This would be saved to database in a real implementation
        }
        
        System.out.println("Sample rooms created for testing");
    }
    
    private static void createSampleUsers(UserDAO userDAO) {
        // Sample admin user
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword("admin123");
        admin.setEmail("admin@dmc.com");
        admin.setFirstName("System");
        admin.setLastName("Administrator");
        admin.setPhone("+251911111111");
        admin.setUserType("admin");
        
        // Sample hotel manager
        User manager = new User();
        manager.setUsername("manager");
        manager.setPassword("manager123");
        manager.setEmail("manager@gozamen.com");
        manager.setFirstName("Alemu");
        manager.setLastName("Tesfaye");
        manager.setPhone("+251922222222");
        manager.setUserType("hotel_manager");
        manager.setHotelId(1);
        
        // Sample customer
        User customer = new User();
        customer.setUsername("customer");
        customer.setPassword("customer123");
        customer.setEmail("customer@test.com");
        customer.setFirstName("Test");
        customer.setLastName("Customer");
        customer.setPhone("+251933333333");
        customer.setUserType("customer");
        
        // These would be saved to database in a real implementation
        System.out.println("Sample users created: admin, manager, customer");
    }
}