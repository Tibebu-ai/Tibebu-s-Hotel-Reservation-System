package com.servlet;

import com.dao.UserDAO;
import com.dao.HotelDAO;
import com.model.User;
import com.model.Hotel;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/admin/users")
public class UserManagementServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;
    private HotelDAO hotelDAO;
    
    public void init() throws ServletException {
        userDAO = new UserDAO();
        hotelDAO = new HotelDAO();
    }
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null || !"admin".equals(currentUser.getUserType())) {
            response.sendRedirect("../login");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("edit".equals(action)) {
            showEditUserForm(out, request, response, session);
        } else if ("update".equals(action)) {
            updateUser(out, request, response, session);
        } else if ("toggle".equals(action)) {
            toggleUserStatus(out, request, response, session);
        } else if ("create".equals(action)) {
            showCreateUserForm(out, request, session);
        } else if ("save".equals(action)) {
            createUser(out, request, response, session);
        } else {
            listUsers(out, session);
        }
    }
    
    private void listUsers(PrintWriter out, HttpSession session) {
        printHeader(out, "User Management", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='page-header'>");
        out.println("        <h2>User Management</h2>");
        out.println("        <p>Manage all system users</p>");
        out.println("    </div>");
        
        out.println("    <div class='admin-actions'>");
        out.println("        <a href='users?action=create' class='btn btn-primary'>Create New User</a>");
        out.println("        <a href='../admin/dashboard' class='btn btn-secondary'>Back to Dashboard</a>");
        out.println("    </div>");
        
        List<User> users = userDAO.getAllUsers();
        
        // User Statistics
        out.println("    <div class='stats-grid'>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>👥</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Total Users</h3>");
        out.println("                <p class='stat-number'>" + users.size() + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>👑</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Admins</h3>");
        out.println("                <p class='stat-number'>" + countUsersByType(users, "admin") + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>🏨</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Hotel Staff</h3>");
        out.println("                <p class='stat-number'>" + (countUsersByType(users, "hotel_manager") + countUsersByType(users, "receptionist")) + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("        <div class='stat-card'>");
        out.println("            <div class='stat-icon'>👤</div>");
        out.println("            <div class='stat-info'>");
        out.println("                <h3>Customers</h3>");
        out.println("                <p class='stat-number'>" + countUsersByType(users, "customer") + "</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='data-section'>");
        out.println("    <table class='data-table'>");
        out.println("        <thead>");
        out.println("            <tr>");
        out.println("                <th>ID</th>");
        out.println("                <th>Username</th>");
        out.println("                <th>Name</th>");
        out.println("                <th>Email</th>");
        out.println("                <th>Phone</th>");
        out.println("                <th>User Type</th>");
        out.println("                <th>Hotel</th>");
        out.println("                <th>Status</th>");
        out.println("                <th>Actions</th>");
        out.println("            </tr>");
        out.println("        </thead>");
        out.println("        <tbody>");
        
        if (users.isEmpty()) {
            out.println("        <tr>");
            out.println("            <td colspan='9' class='no-data'>No users found</td>");
            out.println("        </tr>");
        } else {
            for (User user : users) {
                // FIXED: Use null-safe methods
                String hotelName = "N/A";
                if (user.getHotelId() != null) {
                    Hotel hotel = hotelDAO.getHotelById(user.getHotelId());
                    hotelName = hotel != null ? hotel.getHotelName() : "Hotel #" + user.getHotelId();
                }
                
                out.println("        <tr>");
                out.println("            <td>" + user.getUserId() + "</td>");
                out.println("            <td>" + escapeHtml(user.getUsername()) + "</td>");
                out.println("            <td>" + escapeHtml(user.getFirstName()) + " " + escapeHtml(user.getLastName()) + "</td>");
                out.println("            <td>" + escapeHtml(user.getEmail()) + "</td>");
                out.println("            <td>" + escapeHtml(user.getPhone()) + "</td>");
                out.println("            <td><span class='user-type-badge user-type-" + user.getUserType() + "'>" + 
                           getDisplayUserType(user.getUserType()) + "</span></td>");
                out.println("            <td>" + escapeHtml(hotelName) + "</td>");
                out.println("            <td><span class='status-" + (user.isActive() ? "active" : "inactive") + "'>" + 
                           (user.isActive() ? "Active" : "Inactive") + "</span></td>");
                out.println("            <td class='action-buttons'>");
                out.println("                <a href='users?action=edit&id=" + user.getUserId() + "' class='btn-small' title='Edit User'>");
                out.println("                    <i class='fas fa-edit'></i> Edit");
                out.println("                </a>");
                out.println("                <a href='users?action=toggle&id=" + user.getUserId() + "&status=" + !user.isActive() + "' class='btn-small " + 
                           (user.isActive() ? "btn-danger" : "btn-success") + "' title='" + 
                           (user.isActive() ? "Deactivate User" : "Activate User") + "' onclick='return confirm(\"Are you sure you want to " + 
                           (user.isActive() ? "deactivate" : "activate") + " this user?\")'>");
                out.println("                    <i class='fas fa-power-off'></i> " + (user.isActive() ? "Deactivate" : "Activate"));
                out.println("                </a>");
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
    
    private void showCreateUserForm(PrintWriter out, HttpServletRequest request, HttpSession session) {
        List<Hotel> hotels = hotelDAO.getAllHotels();
        
        printHeader(out, "Create New User", session);
        out.println("<div class='content-container'>");
        out.println("    <h2>Create New User</h2>");
        out.println("    <form method='post' action='users?action=save' class='user-form'>");
        
        out.println("        <div class='form-section'>");
        out.println("            <h3>Account Information</h3>");
        out.println("            <div class='form-grid'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='username'>Username *</label>");
        out.println("                    <input type='text' id='username' name='username' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='password'>Password *</label>");
        out.println("                    <input type='password' id='password' name='password' required>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='form-section'>");
        out.println("            <h3>Personal Information</h3>");
        out.println("            <div class='form-grid'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='firstName'>First Name *</label>");
        out.println("                    <input type='text' id='firstName' name='firstName' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='lastName'>Last Name *</label>");
        out.println("                    <input type='text' id='lastName' name='lastName' required>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("            <div class='form-grid'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='email'>Email *</label>");
        out.println("                    <input type='email' id='email' name='email' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='phone'>Phone Number *</label>");
        out.println("                    <input type='tel' id='phone' name='phone' required>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='address'>Address</label>");
        out.println("                <textarea id='address' name='address' rows='3' placeholder='Enter user address'></textarea>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='form-section'>");
        out.println("            <h3>Role & Permissions</h3>");
        out.println("            <div class='form-grid'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='userType'>User Type *</label>");
        out.println("                    <select id='userType' name='userType' required onchange='toggleHotelSelection()'>");
        out.println("                        <option value=''>Select User Type</option>");
        out.println("                        <option value='admin'>Admin</option>");
        out.println("                        <option value='hotel_manager'>Hotel Manager</option>");
        out.println("                        <option value='receptionist'>Receptionist</option>");
        out.println("                        <option value='customer'>Customer</option>");
        out.println("                    </select>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='hotelId'>Assigned Hotel</label>");
        out.println("                    <select id='hotelId' name='hotelId'>");
        out.println("                        <option value=''>No Hotel Assigned</option>");
        for (Hotel hotel : hotels) {
            out.println("                        <option value='" + hotel.getHotelId() + "'>" + 
                       escapeHtml(hotel.getHotelName()) + " - " + escapeHtml(hotel.getLocation()) + "</option>");
        }
        out.println("                    </select>");
        out.println("                    <small class='form-help'>Required for Hotel Manager and Receptionist roles</small>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='isActive'>Account Status</label>");
        out.println("                <select id='isActive' name='isActive' required>");
        out.println("                    <option value='true' selected>Active</option>");
        out.println("                    <option value='false'>Inactive</option>");
        out.println("                </select>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='form-actions'>");
        out.println("            <button type='submit' class='btn btn-primary'>Create User</button>");
        out.println("            <a href='users' class='btn btn-secondary'>Cancel</a>");
        out.println("        </div>");
        out.println("    </form>");
        out.println("</div>");
        
        // JavaScript for dynamic form behavior
        out.println("<script>");
        out.println("function toggleHotelSelection() {");
        out.println("    const userType = document.getElementById('userType').value;");
        out.println("    const hotelSelect = document.getElementById('hotelId');");
        out.println("    if (userType === 'hotel_manager' || userType === 'receptionist') {");
        out.println("        hotelSelect.required = true;");
        out.println("    } else {");
        out.println("        hotelSelect.required = false;");
        out.println("    }");
        out.println("}");
        out.println("</script>");
        printFooter(out);
    }
    
    private void showEditUserForm(PrintWriter out, HttpServletRequest request, HttpServletResponse response, HttpSession session) throws IOException {
        try {
            int userId = Integer.parseInt(request.getParameter("id"));
            User user = userDAO.getUserById(userId);
            
            if (user == null) {
                response.sendRedirect("users");
                return;
            }
            
            List<Hotel> hotels = hotelDAO.getAllHotels();
            
            printHeader(out, "Edit User - " + user.getUsername(), session);
            out.println("<div class='content-container'>");
            out.println("    <h2>Edit User</h2>");
            out.println("    <form method='post' action='users?action=update' class='user-form'>");
            out.println("        <input type='hidden' name='userId' value='" + user.getUserId() + "'>");
            
            out.println("        <div class='form-section'>");
            out.println("            <h3>Personal Information</h3>");
            out.println("            <div class='form-grid'>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='firstName'>First Name *</label>");
            out.println("                    <input type='text' id='firstName' name='firstName' value='" + escapeHtml(user.getFirstName()) + "' required>");
            out.println("                </div>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='lastName'>Last Name *</label>");
            out.println("                    <input type='text' id='lastName' name='lastName' value='" + escapeHtml(user.getLastName()) + "' required>");
            out.println("                </div>");
            out.println("            </div>");
            out.println("            <div class='form-grid'>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='email'>Email *</label>");
            out.println("                    <input type='email' id='email' name='email' value='" + escapeHtml(user.getEmail()) + "' required>");
            out.println("                </div>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='phone'>Phone Number *</label>");
            out.println("                    <input type='tel' id='phone' name='phone' value='" + escapeHtml(user.getPhone()) + "' required>");
            out.println("                </div>");
            out.println("            </div>");
            out.println("            <div class='form-group'>");
            out.println("                <label for='address'>Address</label>");
            out.println("                <textarea id='address' name='address' rows='3' placeholder='Enter user address'>" + 
                       escapeHtml(user.getAddress() != null ? user.getAddress() : "") + "</textarea>");
            out.println("            </div>");
            out.println("        </div>");
            
            out.println("        <div class='form-section'>");
            out.println("            <h3>Role & Permissions</h3>");
            out.println("            <div class='form-grid'>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='userType'>User Type *</label>");
            out.println("                    <select id='userType' name='userType' required>");
            out.println("                        <option value='admin' " + ("admin".equals(user.getUserType()) ? "selected" : "") + ">Admin</option>");
            out.println("                        <option value='hotel_manager' " + ("hotel_manager".equals(user.getUserType()) ? "selected" : "") + ">Hotel Manager</option>");
            out.println("                        <option value='receptionist' " + ("receptionist".equals(user.getUserType()) ? "selected" : "") + ">Receptionist</option>");
            out.println("                        <option value='customer' " + ("customer".equals(user.getUserType()) ? "selected" : "") + ">Customer</option>");
            out.println("            </select>");
            out.println("                </div>");
            out.println("                <div class='form-group'>");
            out.println("                    <label for='hotelId'>Assigned Hotel</label>");
            out.println("                    <select id='hotelId' name='hotelId'>");
            out.println("                        <option value=''>No Hotel Assigned</option>");
            for (Hotel hotel : hotels) {
                String selected = (user.getHotelId() != null && user.getHotelId() == hotel.getHotelId()) ? "selected" : "";
                out.println("                        <option value='" + hotel.getHotelId() + "' " + selected + ">" + 
                           escapeHtml(hotel.getHotelName()) + " - " + escapeHtml(hotel.getLocation()) + "</option>");
            }
            out.println("                    </select>");
            out.println("                </div>");
            out.println("            </div>");
            out.println("            <div class='form-group'>");
            out.println("                <label for='isActive'>Account Status</label>");
            out.println("                <select id='isActive' name='isActive' required>");
            out.println("                    <option value='true' " + (user.isActive() ? "selected" : "") + ">Active</option>");
            out.println("                    <option value='false' " + (!user.isActive() ? "selected" : "") + ">Inactive</option>");
            out.println("                </select>");
            out.println("            </div>");
            out.println("        </div>");
            
            out.println("        <div class='form-actions'>");
            out.println("            <button type='submit' class='btn btn-primary'>Update User</button>");
            out.println("            <a href='users' class='btn btn-secondary'>Cancel</a>");
            out.println("        </div>");
            out.println("    </form>");
            out.println("</div>");
            printFooter(out);
            
        } catch (NumberFormatException e) {
            response.sendRedirect("users");
        }
    }
    
    private void updateUser(PrintWriter out, HttpServletRequest request, HttpServletResponse response, HttpSession session) throws IOException {
        try {
            User user = new User();
            user.setUserId(Integer.parseInt(request.getParameter("userId")));
            user.setFirstName(request.getParameter("firstName"));
            user.setLastName(request.getParameter("lastName"));
            user.setEmail(request.getParameter("email"));
            user.setPhone(request.getParameter("phone"));
            user.setAddress(request.getParameter("address"));
            user.setUserType(request.getParameter("userType"));
            
            String hotelIdParam = request.getParameter("hotelId");
            if (hotelIdParam != null && !hotelIdParam.isEmpty()) {
                user.setHotelId(Integer.parseInt(hotelIdParam));
            } else {
                user.setHotelId(null);
            }
            
            user.setActive(Boolean.parseBoolean(request.getParameter("isActive")));
            
            boolean success = userDAO.updateUser(user);
            
            if (success) {
                session.setAttribute("successMessage", "User updated successfully!");
                response.sendRedirect("users");
            } else {
                printHeader(out, "Update Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error-message'>");
                out.println("        <h2>Update Failed</h2>");
                out.println("        <p>Sorry, there was an error updating the user.</p>");
                out.println("        <a href='users?action=edit&id=" + user.getUserId() + "' class='btn'>Try Again</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("users");
        }
    }
    
    private void createUser(PrintWriter out, HttpServletRequest request, HttpServletResponse response, HttpSession session) throws IOException {
        try {
            User user = new User();
            user.setUsername(request.getParameter("username"));
            user.setPassword(request.getParameter("password")); // This should be hashed in production
            user.setFirstName(request.getParameter("firstName"));
            user.setLastName(request.getParameter("lastName"));
            user.setEmail(request.getParameter("email"));
            user.setPhone(request.getParameter("phone"));
            user.setAddress(request.getParameter("address"));
            user.setUserType(request.getParameter("userType"));
            
            String hotelIdParam = request.getParameter("hotelId");
            if (hotelIdParam != null && !hotelIdParam.isEmpty()) {
                user.setHotelId(Integer.parseInt(hotelIdParam));
            } else {
                user.setHotelId(null);
            }
            
            user.setActive(Boolean.parseBoolean(request.getParameter("isActive")));
            
            boolean success = userDAO.createUser(user);
            
            if (success) {
                session.setAttribute("successMessage", "User created successfully!");
                response.sendRedirect("users");
            } else {
                printHeader(out, "Create Failed", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error-message'>");
                out.println("        <h2>Create Failed</h2>");
                out.println("        <p>Sorry, there was an error creating the user. The username might already exist.</p>");
                out.println("        <a href='users?action=create' class='btn'>Try Again</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("users?action=create");
        }
    }
    
    private void toggleUserStatus(PrintWriter out, HttpServletRequest request, HttpServletResponse response, HttpSession session) throws IOException {
        try {
            int userId = Integer.parseInt(request.getParameter("id"));
            boolean newStatus = Boolean.parseBoolean(request.getParameter("status"));
            
            User user = userDAO.getUserById(userId);
            
            if (user != null) {
                user.setActive(newStatus);
                boolean success = userDAO.updateUser(user);
                
                if (success) {
                    session.setAttribute("successMessage", "User " + (newStatus ? "activated" : "deactivated") + " successfully!");
                    response.sendRedirect("users");
                    return;
                }
            }
            
            printHeader(out, "Error", session);
            out.println("<div class='content-container'>");
            out.println("    <div class='error-message'>");
            out.println("        <h2>Operation Failed</h2>");
            out.println("        <p>Failed to update user status.</p>");
            out.println("    </div>");
            out.println("    <a href='users' class='btn'>Back to User Management</a>");
            out.println("</div>");
            printFooter(out);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("users");
        }
    }
    
    // Helper methods
    private int countUsersByType(List<User> users, String userType) {
        return (int) users.stream()
                .filter(user -> userType.equals(user.getUserType()))
                .count();
    }
    
    private String getDisplayUserType(String userType) {
        switch (userType) {
            case "admin": return "Admin";
            case "hotel_manager": return "Hotel Manager";
            case "receptionist": return "Receptionist";
            case "customer": return "Customer";
            default: return userType;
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