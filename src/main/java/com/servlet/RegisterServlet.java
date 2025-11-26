package com.servlet;

import com.dao.UserDAO;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/register")
public class RegisterServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;
    
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        // Check if user is already logged in
        if (session.getAttribute("user") != null) {
            response.sendRedirect("home");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("create".equals(action)) {
            createUser(out, request, response, session);
        } else {
            showRegistrationForm(out, session);
        }
    }
    
    private void showRegistrationForm(PrintWriter out, HttpSession session) {
        printHeader(out, "Register", session);
        out.println("<div class='content-container'>");
        out.println("    <h2>Create New Account</h2>");
        out.println("    <form method='post' action='register?action=create' onsubmit='return validateRegistrationForm()'>");
        out.println("        <div class='form-row'>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='firstName'>First Name *</label>");
        out.println("                <input type='text' id='firstName' name='firstName' required>");
        out.println("            </div>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='lastName'>Last Name *</label>");
        out.println("                <input type='text' id='lastName' name='lastName' required>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("        <div class='form-group'>");
        out.println("            <label for='username'>Username *</label>");
        out.println("            <input type='text' id='username' name='username' required>");
        out.println("        </div>");
        out.println("        <div class='form-group'>");
        out.println("            <label for='email'>Email *</label>");
        out.println("            <input type='email' id='email' name='email' required>");
        out.println("        </div>");
        out.println("        <div class='form-group'>");
        out.println("            <label for='phone'>Phone Number *</label>");
        out.println("            <input type='tel' id='phone' name='phone' required>");
        out.println("        </div>");
        out.println("        <div class='form-group'>");
        out.println("            <label for='address'>Address</label>");
        out.println("            <textarea id='address' name='address' rows='3'></textarea>");
        out.println("        </div>");
        out.println("        <div class='form-row'>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='password'>Password *</label>");
        out.println("                <input type='password' id='password' name='password' required>");
        out.println("            </div>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='confirmPassword'>Confirm Password *</label>");
        out.println("                <input type='password' id='confirmPassword' name='confirmPassword' required>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("        <div class='form-group'>");
        out.println("            <label for='userType'>Account Type *</label>");
        out.println("            <select id='userType' name='userType' required>");
        out.println("                <option value=''>Select account type</option>");
        out.println("                <option value='customer'>Customer</option>");
        out.println("                <option value='hotel_manager'>Hotel Manager</option>");
        out.println("                <option value='receptionist'>Receptionist</option>");
        out.println("            </select>");
        out.println("        </div>");
        out.println("        <div class='form-group' id='hotelSelection' style='display: none;'>");
        out.println("            <label for='hotelId'>Select Hotel</label>");
        out.println("            <select id='hotelId' name='hotelId'>");
        out.println("                <option value=''>Select hotel</option>");
        out.println("                <option value='1'>Gozamen Hotel</option>");
        out.println("                <option value='2'>Abima Hotel</option>");
        out.println("                <option value='3'>LBS Hotel</option>");
        out.println("                <option value='4'>Shebel Hotel</option>");
        out.println("                <option value='5'>Sewnet Degu Hotel</option>");
        out.println("                <option value='6'>FM International Hotel</option>");
        out.println("                <option value='7'>Tilik Hotel</option>");
        out.println("                <option value='8'>Nubia Hotel</option>");
        out.println("                <option value='9'>Wass Hotel</option>");
        out.println("                <option value='10'>Tadele Getahun Hotel</option>");
        out.println("                <option value='11'>Menber Pension</option>");
        out.println("                <option value='12'>Tamiru Hotel</option>");
        out.println("                <option value='13'>Terefe and Sinetshay Hotel</option>");
        out.println("                <option value='14'>Inemae Park Hotel</option>");
        out.println("                <option value='15'>Paradise Hotel</option>");
        out.println("                <option value='16'>Mulu Eco Lodge</option>");
        out.println("            </select>");
        out.println("        </div>");
        out.println("        <button type='submit'>Create Account</button>");
        out.println("        <p style='margin-top: 1rem;'>Already have an account? <a href='login'>Login here</a></p>");
        out.println("    </form>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void createUser(PrintWriter out, HttpServletRequest request, HttpServletResponse response, HttpSession session) throws IOException {
        try {
            System.out.println("=== REGISTRATION PROCESS STARTED ===");
            
            // Get all parameters and log them
            String firstName = request.getParameter("firstName");
            String lastName = request.getParameter("lastName");
            String username = request.getParameter("username");
            String password = request.getParameter("password");
            String email = request.getParameter("email");
            String phone = request.getParameter("phone");
            String address = request.getParameter("address");
            String userType = request.getParameter("userType");
            String hotelIdParam = request.getParameter("hotelId");
            
            // Debug: Print all received parameters
            System.out.println("Registration Parameters:");
            System.out.println("First Name: " + firstName);
            System.out.println("Last Name: " + lastName);
            System.out.println("Username: " + username);
            System.out.println("Password: " + password);
            System.out.println("Email: " + email);
            System.out.println("Phone: " + phone);
            System.out.println("Address: " + address);
            System.out.println("User Type: " + userType);
            System.out.println("Hotel ID: " + hotelIdParam);
            
            User user = new User();
            user.setFirstName(firstName);
            user.setLastName(lastName);
            user.setUsername(username);
            user.setPassword(password);
            user.setEmail(email);
            user.setPhone(phone);
            user.setAddress(address);
            user.setUserType(userType);
            user.setActive(true); // THIS WAS MISSING - SET USER AS ACTIVE
            
            // Handle hotel ID - required for hotel_manager and receptionist
            if (hotelIdParam != null && !hotelIdParam.isEmpty()) {
                user.setHotelId(Integer.parseInt(hotelIdParam));
            } else if ("hotel_manager".equals(userType) || "receptionist".equals(userType)) {
                // If hotel ID is required but not provided, show error
                printHeader(out, "Registration Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error'>");
                out.println("        <h2>Registration Failed</h2>");
                out.println("        <p>Hotel selection is required for " + userType + " accounts.</p>");
                out.println("        <a href='register' class='btn'>Try Again</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            // Debug: Show user object before creating
            System.out.println("User object created:");
            System.out.println("Username: " + user.getUsername());
            System.out.println("Email: " + user.getEmail());
            System.out.println("User Type: " + user.getUserType());
            System.out.println("Active: " + user.isActive());
            System.out.println("Hotel ID: " + user.getHotelId());
            
            boolean success = userDAO.createUser(user);
            
            System.out.println("Registration result: " + success);
            
            printHeader(out, "Registration Result", session);
            out.println("<div class='content-container'>");
            if (success) {
                out.println("    <div class='success'>");
                out.println("        <h2>Registration Successful!</h2>");
                out.println("        <p>Your account has been created successfully.</p>");
                out.println("        <p>You can now <a href='login'>login</a> to your account.</p>");
                out.println("    </div>");
                
                // Don't redirect if you're already writing output
                // response.sendRedirect("login?message=registered&username=" + user.getUsername());
            } else {
                out.println("    <div class='error'>");
                out.println("        <h2>Registration Failed</h2>");
                out.println("        <p>Sorry, there was an error creating your account. The username or email might already exist.</p>");
                out.println("        <a href='register' class='btn'>Try Again</a>");
                out.println("    </div>");
            }
            out.println("</div>");
            printFooter(out);
            
        } catch (Exception e) {
            System.err.println("Error during registration: " + e.getMessage());
            e.printStackTrace();
            response.sendRedirect("register?error=registration_failed");
        }
    }
    }