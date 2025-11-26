package com.servlet;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/privacy")
public class PrivacyServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        printHeader(out, "Privacy Policy", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='page-header'>");
        out.println("        <h1>🔒 Privacy Policy</h1>");
        out.println("        <p>Last updated: " + java.time.LocalDate.now() + "</p>");
        out.println("    </div>");
        
        out.println("    <div class='legal-content'>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>1. Information We Collect</h2>");
        out.println("            <p>We collect information you provide directly to us, including:</p>");
        out.println("            <ul>");
        out.println("                <li><strong>Personal Information:</strong> Name, email address, phone number</li>");
        out.println("                <li><strong>Booking Information:</strong> Hotel preferences, dates, special requests</li>");
        out.println("                <li><strong>Payment Information:</strong> Payment method details (processed securely)</li>");
        out.println("                <li><strong>Technical Information:</strong> IP address, browser type, device information</li>");
        out.println("            </ul>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>2. How We Use Your Information</h2>");
        out.println("            <p>We use the information we collect to:</p>");
        out.println("            <ul>");
        out.println("                <li>Process and manage your hotel reservations</li>");
        out.println("                <li>Provide customer support</li>");
        out.println("                <li>Send booking confirmations and updates</li>");
        out.println("                <li>Improve our services and user experience</li>");
        out.println("                <li>Comply with legal obligations</li>");
        out.println("            </ul>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>3. Information Sharing</h2>");
        out.println("            <p>We do not sell or rent your personal information to third parties. We may share your information with:</p>");
        out.println("            <ul>");
        out.println("                <li><strong>Hotels:</strong> To fulfill your reservations</li>");
        out.println("                <li><strong>Service Providers:</strong> Payment processors and technical support</li>");
        out.println("                <li><strong>Legal Authorities:</strong> When required by law</li>");
        out.println("            </ul>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>4. Data Security</h2>");
        out.println("            <p>We implement appropriate security measures to protect your personal information against unauthorized access, alteration, or destruction. However, no internet transmission is completely secure.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>5. Data Retention</h2>");
        out.println("            <p>We retain your personal information for as long as necessary to fulfill the purposes outlined in this policy, unless a longer retention period is required by law.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>6. Your Rights</h2>");
        out.println("            <p>You have the right to:</p>");
        out.println("            <ul>");
        out.println("                <li>Access your personal information</li>");
        out.println("                <li>Correct inaccurate information</li>");
        out.println("                <li>Request deletion of your information</li>");
        out.println("                <li>Object to processing of your information</li>");
        out.println("                <li>Request data portability</li>");
        out.println("            </ul>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>7. Cookies and Tracking</h2>");
        out.println("            <p>We use cookies and similar tracking technologies to track activity on our system and hold certain information. Cookies are files with small amount of data which may include an anonymous unique identifier.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>8. Third-Party Services</h2>");
        out.println("            <p>Our system may contain links to other sites that are not operated by us. We have no control over and assume no responsibility for the content, privacy policies, or practices of any third-party sites or services.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>9. Children's Privacy</h2>");
        out.println("            <p>Our system does not address anyone under the age of 18. We do not knowingly collect personal identifiable information from children under 18.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>10. Changes to This Policy</h2>");
        out.println("            <p>We may update our Privacy Policy from time to time. We will notify you of any changes by posting the new Privacy Policy on this page and updating the \"last updated\" date.</p>");
        out.println("        </section>");
        
        out.println("        <section class='legal-section'>");
        out.println("            <h2>11. Contact Us</h2>");
        out.println("            <p>If you have any questions about this Privacy Policy, please contact us:</p>");
        out.println("            <p>Email: privacy@dmu.edu.et</p>");
        out.println("            <p>Phone: +251 58 771 2345</p>");
        out.println("            <p>Address: Information Technology Department, Debre Markos University</p>");
        out.println("        </section>");
        
        out.println("    </div>");
        
        out.println("    <div class='action-buttons'>");
        out.println("        <a href='terms' class='btn'>📄 Terms of Service</a>");
        out.println("        <a href='contact' class='btn'>📞 Contact Us</a>");
        out.println("        <a href='home' class='btn btn-secondary'>🏠 Back to Home</a>");
        out.println("    </div>");
        
        out.println("</div>");
        printFooter(out);
    }
}
