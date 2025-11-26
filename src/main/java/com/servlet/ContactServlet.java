package com.servlet;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/contact")
public class ContactServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        String action = request.getParameter("action");
        
        if ("submit".equals(action)) {
            submitContactForm(out, request, session);
        } else {
            showContactForm(out, session);
        }
    }
    
    private void showContactForm(PrintWriter out, HttpSession session) {
        printHeader(out, "Contact Us", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='page-header'>");
        out.println("        <h1>📞 Contact Us</h1>");
        out.println("        <p>Get in touch with our team for any inquiries or support</p>");
        out.println("    </div>");
        
        out.println("    <div class='contact-layout'>");
        out.println("        <div class='contact-info'>");
        out.println("            <h2>Our Information</h2>");
        out.println("            <div class='contact-item'>");
        out.println("                <div class='contact-icon'>🏫</div>");
        out.println("                <div class='contact-details'>");
        out.println("                    <h3>Debre Markos University</h3>");
        out.println("                    <p>Information Technology Department</p>");
        out.println("                    <p>Debre Markos, Ethiopia</p>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("            <div class='contact-item'>");
        out.println("                <div class='contact-icon'>📧</div>");
        out.println("                <div class='contact-details'>");
        out.println("                    <h3>Email</h3>");
        out.println("                    <p>it.department@dmu.edu.et</p>");
        out.println("                    <p>yohannistibebu6270@gmail.com</p>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("            <div class='contact-item'>");
        out.println("                <div class='contact-icon'>📞</div>");
        out.println("                <div class='contact-details'>");
        out.println("                    <h3>Phone</h3>");
        out.println("                    <p>+251 58 771 2345</p>");
        out.println("                    <p>+251 58 771 2346</p>");
        out.println("                    <p>+251 94 178 3605</p>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("            <div class='contact-item'>");
        out.println("                <div class='contact-icon'>🕒</div>");
        out.println("                <div class='contact-details'>");
        out.println("                    <h3>Working Hours</h3>");
        out.println("                    <p>Monday - Friday: 8:00 AM - 5:00 PM</p>");
        out.println("                    <p>Saturday: 9:00 AM - 1:00 PM</p>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='contact-form-section'>");
        out.println("            <h2>Send us a Message</h2>");
        out.println("            <form method='post' action='contact?action=submit' class='contact-form'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='name'>Full Name *</label>");
        out.println("                    <input type='text' id='name' name='name' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='email'>Email Address *</label>");
        out.println("                    <input type='email' id='email' name='email' required>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='phone'>Phone Number</label>");
        out.println("                    <input type='tel' id='phone' name='phone'>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='subject'>Subject *</label>");
        out.println("                    <select id='subject' name='subject' required>");
        out.println("                        <option value=''>Select a subject</option>");
        out.println("                        <option value='general'>General Inquiry</option>");
        out.println("                        <option value='technical'>Technical Support</option>");
        out.println("                        <option value='booking'>Booking Assistance</option>");
        out.println("                        <option value='feedback'>Feedback</option>");
        out.println("                        <option value='other'>Other</option>");
        out.println("                    </select>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='message'>Message *</label>");
        out.println("                    <textarea id='message' name='message' rows='6' required placeholder='Please describe your inquiry in detail...'></textarea>");
        out.println("                </div>");
        out.println("                <button type='submit' class='btn btn-primary'>Send Message</button>");
        out.println("            </form>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='action-buttons'>");
        out.println("        <a href='designers' class='btn'>👨‍💻 Meet Our Team</a>");
        out.println("        <a href='terms' class='btn'>📄 Terms of Service</a>");
        out.println("        <a href='privacy' class='btn'>🔒 Privacy Policy</a>");
        out.println("    </div>");
        
        out.println("</div>");
        printFooter(out);
    }
    
    private void submitContactForm(PrintWriter out, HttpServletRequest request, HttpSession session) {
        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String subject = request.getParameter("subject");
        String message = request.getParameter("message");
        
        printHeader(out, "Message Sent", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='success-message'>");
        out.println("        <div class='success-icon'>✅</div>");
        out.println("        <h2>Thank You for Contacting Us!</h2>");
        out.println("        <p>Your message has been received successfully. We'll get back to you within 24 hours.</p>");
        out.println("        <div class='message-summary'>");
        out.println("            <p><strong>Name:</strong> " + name + "</p>");
        out.println("            <p><strong>Email:</strong> " + email + "</p>");
        if (phone != null && !phone.isEmpty()) {
            out.println("            <p><strong>Phone:</strong> " + phone + "</p>");
        }
        out.println("            <p><strong>Subject:</strong> " + getSubjectDisplayName(subject) + "</p>");
        out.println("        </div>");
        out.println("        <div class='action-buttons'>");
        out.println("            <a href='contact' class='btn'>Send Another Message</a>");
        out.println("            <a href='home' class='btn btn-secondary'>Back to Home</a>");
        out.println("        </div>");
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
    
    private String getSubjectDisplayName(String subject) {
        switch (subject) {
            case "general": return "General Inquiry";
            case "technical": return "Technical Support";
            case "booking": return "Booking Assistance";
            case "feedback": return "Feedback";
            case "other": return "Other";
            default: return subject;
        }
    }
}