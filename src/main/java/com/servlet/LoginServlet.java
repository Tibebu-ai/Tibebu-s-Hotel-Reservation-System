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

@WebServlet("/login")
public class LoginServlet extends BaseServlet {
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
        
        if ("authenticate".equals(action)) {
            authenticateUser(out, request, response, session);
        } else {
            showLoginForm(out, session, request);
        }
    }
    
    private void authenticateUser(PrintWriter out, HttpServletRequest request, 
                                 HttpServletResponse response, HttpSession session) throws IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String rememberMe = request.getParameter("remember");
        
        // Basic rate limiting using session
        Integer loginAttempts = (Integer) session.getAttribute("loginAttempts");
        if (loginAttempts == null) {
            loginAttempts = 0;
        }
        
        // Enhanced security: Limit login attempts
        if (loginAttempts >= 5) {
            showLoginFormWithError(out, session, "Too many failed login attempts. Please wait 15 minutes or contact administrator.");
            return;
        }
        
        // Input validation
        if (username == null || username.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            session.setAttribute("loginAttempts", loginAttempts + 1);
            showLoginFormWithError(out, session, "Please enter both username and password.");
            return;
        }
        
        // Trim and sanitize inputs
        username = username.trim();
        
        User user = userDAO.authenticateUser(username, password);
        
        if (user != null) {
            // Reset login attempts on successful login
            session.removeAttribute("loginAttempts");
            
            if (!user.isActive()) {
                session.setAttribute("loginAttempts", loginAttempts + 1);
                showLoginFormWithError(out, session, "Account is deactivated. Please contact administrator.");
                return;
            }
            
            // SECURITY: Invalidate old session to prevent session fixation
            session.invalidate();
            session = request.getSession(true);
            
            // Set user in new session
            session.setAttribute("user", user);
            
            // Set session timeout based on "Remember Me" selection
            if ("on".equals(rememberMe)) {
                session.setMaxInactiveInterval(7 * 24 * 60 * 60); // 7 days
            } else {
                session.setMaxInactiveInterval(30 * 60); // 30 minutes for regular sessions
            }
            
            // Log login activity (you can add this to your logging system)
            System.out.println("User logged in: " + username + " (" + user.getUserType() + ")");
            
            // Redirect based on user role
            redirectBasedOnRole(response, user);
            
        } else {
            // Increment failed login attempts
            session.setAttribute("loginAttempts", loginAttempts + 1);
            
            // Provide specific error message based on attempt count
            String errorMsg = "Invalid username or password!";
            if (loginAttempts >= 2) {
                errorMsg += " You have " + (5 - loginAttempts) + " attempts remaining.";
            }
            showLoginFormWithError(out, session, errorMsg);
        }
    }
    
    private void redirectBasedOnRole(HttpServletResponse response, User user) throws IOException {
        if ("admin".equals(user.getUserType())) {
            response.sendRedirect("admin/dashboard");
        } else if ("hotel_manager".equals(user.getUserType()) || "receptionist".equals(user.getUserType())) {
            // Check if staff user has a hotel assigned
            if (user.getHotelId() == null || user.getHotelId() == 0) {
                response.sendRedirect("staff/profile?error=no_hotel");
            } else {
                response.sendRedirect("home");
            }
        } else {
            response.sendRedirect("home");
        }
    }
    
    private void showLoginForm(PrintWriter out, HttpSession session, HttpServletRequest request) {
        String message = request.getParameter("message");
        String username = request.getParameter("username");
        
        printHeader(out, "Login", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='login-wrapper'>");
        
        // Show success message if redirected from registration
        if ("registered".equals(message)) {
            out.println("    <div class='success-message'>");
            out.println("        <i class='fas fa-check-circle'></i>");
            out.println("        <h3>Registration Successful!</h3>");
            out.println("        <p>Your account has been created. Please login to continue.</p>");
            out.println("    </div>");
        }
        
        // Show success message if redirected from password reset
        if ("password_reset".equals(message)) {
            out.println("    <div class='success-message'>");
            out.println("        <i class='fas fa-check-circle'></i>");
            out.println("        <h3>Password Reset Successful!</h3>");
            out.println("        <p>Your password has been updated. Please login with your new password.</p>");
            out.println("    </div>");
        }
        
        // Show success message if redirected from logout
        if ("logged_out".equals(message)) {
            out.println("    <div class='info-message'>");
            out.println("        <i class='fas fa-info-circle'></i>");
            out.println("        <p>You have been successfully logged out.</p>");
            out.println("    </div>");
        }
        
        // Show session timeout message
        if ("session_expired".equals(message)) {
            out.println("    <div class='warning-message'>");
            out.println("        <i class='fas fa-exclamation-triangle'></i>");
            out.println("        <h3>Session Expired</h3>");
            out.println("        <p>Your session has expired. Please login again to continue.</p>");
            out.println("    </div>");
        }
        
        out.println("        <div class='login-container'>");
        out.println("            <div class='login-header'>");
        out.println("                <h2><i class='fas fa-lock'></i> User Login</h2>");
        out.println("                <p>Access your hotel reservation account</p>");
        out.println("            </div>");
        
        out.println("            <form method='post' action='login?action=authenticate' class='login-form' onsubmit='return validateLoginForm(this)'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='username'><i class='fas fa-user'></i> Username *</label>");
        out.println("                    <input type='text' id='username' name='username' value='" + 
                   (username != null ? escapeHtml(username) : "") + "' required placeholder='Enter your username' autocomplete='username'>");
        out.println("                </div>");
        
        out.println("                <div class='form-group'>");
        out.println("                    <label for='password'><i class='fas fa-key'></i> Password *</label>");
        out.println("                    <input type='password' id='password' name='password' required placeholder='Enter your password' autocomplete='current-password'>");
        out.println("                    <div class='password-toggle'>");
        out.println("                        <input type='checkbox' id='showPassword' onchange='togglePasswordVisibility()'>");
        out.println("                        <label for='showPassword'>Show Password</label>");
        out.println("                    </div>");
        out.println("                </div>");
        
        out.println("                <div class='form-options'>");
        out.println("                    <div class='remember-me'>");
        out.println("                        <input type='checkbox' id='remember' name='remember'>");
        out.println("                        <label for='remember'><i class='fas fa-history'></i> Remember me for 7 days</label>");
        out.println("                    </div>");
        out.println("                </div>");
        
        out.println("                <button type='submit' class='btn btn-primary login-btn' id='loginButton'>");
        out.println("                    <span class='btn-text'><i class='fas fa-sign-in-alt'></i> Login</span>");
        out.println("                    <span class='btn-loading' style='display: none;'>");
        out.println("                        <i class='fas fa-spinner fa-spin'></i> Processing...");
        out.println("                    </span>");
        out.println("                </button>");
        
        out.println("                <div class='login-links'>");
        out.println("                    <a href='password-reset' class='forgot-password'>");
        out.println("                        <i class='fas fa-key'></i> Forgot Password?");
        out.println("                    </a>");
        out.println("                    <a href='register' class='register-link'>");
        out.println("                        <i class='fas fa-user-plus'></i> Create New Account");
        out.println("                    </a>");
        out.println("                </div>");
        out.println("            </form>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void showLoginFormWithError(PrintWriter out, HttpSession session, String errorMessage) {
        String username = "";
        try {
            username = escapeHtml(session.getAttribute("lastAttemptedUsername") != null ? 
                                session.getAttribute("lastAttemptedUsername").toString() : "");
        } catch (Exception e) {
            // Ignore if session is invalid
        }
        
        printHeader(out, "Login", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='login-wrapper'>");
        out.println("        <div class='error-message'>");
        out.println("            <i class='fas fa-exclamation-circle'></i>");
        out.println("            <h3>Login Failed</h3>");
        out.println("            <p>" + escapeHtml(errorMessage) + "</p>");
        out.println("        </div>");
        out.println("        <div class='login-container'>");
        out.println("            <div class='login-header'>");
        out.println("                <h2><i class='fas fa-lock'></i> User Login</h2>");
        out.println("                <p>Access your hotel reservation account</p>");
        out.println("            </div>");
        
        out.println("            <form method='post' action='login?action=authenticate' class='login-form' onsubmit='return validateLoginForm(this)'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='username'><i class='fas fa-user'></i> Username *</label>");
        out.println("                    <input type='text' id='username' name='username' value='" + username + "' required placeholder='Enter your username' autocomplete='username'>");
        out.println("                </div>");
        
        out.println("                <div class='form-group'>");
        out.println("                    <label for='password'><i class='fas fa-key'></i> Password *</label>");
        out.println("                    <input type='password' id='password' name='password' required placeholder='Enter your password' autocomplete='current-password'>");
        out.println("                    <div class='password-toggle'>");
        out.println("                        <input type='checkbox' id='showPassword' onchange='togglePasswordVisibility()'>");
        out.println("                        <label for='showPassword'>Show Password</label>");
        out.println("                    </div>");
        out.println("                </div>");
        
        out.println("                <div class='form-options'>");
        out.println("                    <div class='remember-me'>");
        out.println("                        <input type='checkbox' id='remember' name='remember'>");
        out.println("                        <label for='remember'><i class='fas fa-history'></i> Remember me for 7 days</label>");
        out.println("                    </div>");
        out.println("                </div>");
        
        out.println("                <button type='submit' class='btn btn-primary login-btn' id='loginButton'>");
        out.println("                    <span class='btn-text'><i class='fas fa-sign-in-alt'></i> Login</span>");
        out.println("                    <span class='btn-loading' style='display: none;'>");
        out.println("                        <i class='fas fa-spinner fa-spin'></i> Processing...");
        out.println("                    </span>");
        out.println("                </button>");
        
        out.println("                <div class='login-links'>");
        out.println("                    <a href='password-reset' class='forgot-password'>");
        out.println("                        <i class='fas fa-key'></i> Forgot Password?");
        out.println("                    </a>");
        out.println("                    <a href='register' class='register-link'>");
        out.println("                        <i class='fas fa-user-plus'></i> Create New Account");
        out.println("                    </a>");
        out.println("                </div>");
        out.println("            </form>");
        
        out.println("            <div class='security-notice'>");
        out.println("                <h4><i class='fas fa-shield-alt'></i> Security Notice</h4>");
        out.println("                <p>For security reasons, your account will be temporarily locked after 5 failed login attempts.</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
}