package com.servlet;

import com.dao.UserDAO;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/password-reset")
public class PasswordResetServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;
    
    public void init() throws ServletException {
        userDAO = new UserDAO();
    }
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        String action = request.getParameter("action");
        
        if ("request".equals(action)) {
            requestPasswordReset(out, request);
        } else if ("reset".equals(action)) {
            resetPassword(out, request);
        } else {
            showResetRequestForm(out);
        }
    }
    
    private void showResetRequestForm(PrintWriter out) {
        printHeader(out, "Password Reset", null);
        out.println("<div class='content-container'>");
        out.println("    <h2>Reset Your Password</h2>");
        out.println("    <form method='post' action='password-reset?action=request'>");
        out.println("        <div class='form-group'>");
        out.println("            <label for='email'>Enter your email:</label>");
        out.println("            <input type='email' id='email' name='email' required>");
        out.println("        </div>");
        out.println("        <button type='submit'>Send Reset Link</button>");
        out.println("        <a href='login' class='btn btn-secondary'>Back to Login</a>");
        out.println("    </form>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void requestPasswordReset(PrintWriter out, HttpServletRequest request) {
        String email = request.getParameter("email");
        
        printHeader(out, "Reset Request Sent", null);
        out.println("<div class='content-container'>");
        out.println("    <div class='success'>");
        out.println("        <h2>Reset Link Sent</h2>");
        out.println("        <p>If an account exists with email " + email + ", you will receive a password reset link.</p>");
        out.println("        <p><em>Note: This is a demo. In production, this would send an actual email.</em></p>");
        out.println("        <a href='login' class='btn'>Back to Login</a>");
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void resetPassword(PrintWriter out, HttpServletRequest request) {
        printHeader(out, "Set New Password", null);
        out.println("<div class='content-container'>");
        out.println("    <h2>Set New Password</h2>");
        out.println("    <form method='post' action='password-reset?action=confirm'>");
        out.println("        <div class='form-group'>");
        out.println("            <label for='newPassword'>New Password:</label>");
        out.println("            <input type='password' id='newPassword' name='newPassword' required>");
        out.println("        </div>");
        out.println("        <div class='form-group'>");
        out.println("            <label for='confirmPassword'>Confirm Password:</label>");
        out.println("            <input type='password' id='confirmPassword' name='confirmPassword' required>");
        out.println("        </div>");
        out.println("        <button type='submit'>Reset Password</button>");
        out.println("    </form>");
        out.println("</div>");
        printFooter(out);
    }
}
