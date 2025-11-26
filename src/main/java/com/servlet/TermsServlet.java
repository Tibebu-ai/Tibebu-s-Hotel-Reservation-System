package com.servlet;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/terms")
public class TermsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        printHeader(out, "Terms of Service", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='page-header'>");
        out.println("        <h1>📄 Terms of Service</h1>");
        out.println("        <p>Last updated: " + java.time.LocalDate.now() + "</p>");
        out.println("    </div>");
        
        out.println("    <div class='legal-content'>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>1. Acceptance of Terms</h2>");
        out.println("            <p>By accessing and using the Debre Markos City Hotel Reservation System, you accept and agree to be bound by the terms and provision of this agreement.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>2. Use License</h2>");
        out.println("            <p>Permission is granted to temporarily use this system for personal, non-commercial transitory viewing only. This is the grant of a license, not a transfer of title.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>3. User Account</h2>");
        out.println("            <p>When you create an account with us, you must provide accurate information. You are responsible for safeguarding your password and for all activities that occur under your account.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>4. Booking and Reservations</h2>");
        out.println("            <ul>");
        out.println("                <li>All reservations are subject to availability</li>");
        out.println("                <li>Prices are subject to change without notice</li>");
        out.println("                <li>Cancellation policies vary by hotel</li>");
        out.println("                <li>Check-in and check-out times must be respected</li>");
        out.println("            </ul>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>5. Payments</h2>");
        out.println("            <p>All payments are processed securely. We accept various payment methods as indicated during the booking process. Refunds are subject to our cancellation policy.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>6. Prohibited Uses</h2>");
        out.println("            <p>You may not use our system:</p>");
        out.println("            <ul>");
        out.println("                <li>For any unlawful purpose</li>");
        out.println("                <li>To solicit others to perform illegal acts</li>");
        out.println("                <li>To violate any international regulations</li>");
        out.println("                <li>To harass, abuse, or harm others</li>");
        out.println("                <li>To submit false or misleading information</li>");
        out.println("            </ul>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>7. Termination</h2>");
        out.println("            <p>We may terminate or suspend your account immediately, without prior notice, for conduct that we believe violates these Terms of Service or is harmful to other users.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>8. Limitation of Liability</h2>");
        out.println("            <p>In no event shall Debre Markos University, its students, or its affiliates be liable for any damages arising out of the use or inability to use this system.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>9. Governing Law</h2>");
        out.println("            <p>These Terms shall be governed by the laws of Ethiopia without regard to its conflict of law provisions.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>10. Changes to Terms</h2>");
        out.println("            <p>We reserve the right to modify these terms at any time. We will notify users of any changes by posting the new Terms of Service on this page.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>Contact Information</h2>");
        out.println("            <p>If you have any questions about these Terms, please contact us at:</p>");
        out.println("            <p>Email: legal@dmu.edu.et</p>");
        out.println("            <p>Phone: +251 58 771 2345</p>");
        out.println("        </section>");
        
        out.println("    </div>");
        
        out.println("    <div class='action-buttons'>");
        out.println("        <a href='privacy' class='btn'>🔒 Privacy Policy</a>");
        out.println("        <a href='contact' class='btn'>📞 Contact Us</a>");
        out.println("        <a href='home' class='btn btn-secondary'>🏠 Back to Home</a>");
        out.println("    </div>");
        
        out.println("</div>");
        printFooter(out);
    }
}