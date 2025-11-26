package com.servlet;

import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/about")
public class AboutUsServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        printHeader(out, "About Us", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='about-hero'>");
        out.println("        <h1>About Debre Markos City Hotel Reservation System</h1>");
        out.println("        <p class='hero-subtitle'>Connecting travelers with the finest hotels in Debre Markos</p>");
        out.println("    </div>");
        
        out.println("    <div class='about-section'>");
        out.println("        <div class='about-content'>");
        out.println("            <h2>🏨 Our Story</h2>");
        out.println("            <p>Founded in 2025, the Debre Markos City Hotel Reservation System was created to modernize and streamline the hotel booking experience in our beautiful city. We recognized the need for a centralized platform that connects travelers with the diverse range of accommodation options available in Debre Markos.</p>");
        out.println("            <p>Our system brings together 16 premier hotels, from luxury establishments like Gozamen Hotel to cozy pensions like Menber Pension, offering something for every traveler and budget.</p>");
        out.println("        </div>");
        out.println("        <div class='about-image'>");
        out.println("            <div class='image-placeholder'>🏔️</div>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='about-section reverse'>");
        out.println("        <div class='about-content'>");
        out.println("            <h2>🎯 Our Mission</h2>");
        out.println("            <p>To provide a seamless, efficient, and user-friendly platform that enhances the hotel reservation experience for both travelers and hotel operators in Debre Markos.</p>");
        out.println("            <p>We aim to boost tourism in our city by making it easier for visitors to discover and book accommodations that suit their preferences and needs.</p>");
        out.println("        </div>");
        out.println("        <div class='about-image'>");
        out.println("            <div class='image-placeholder'>🎯</div>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='features-section'>");
        out.println("        <h2>✨ What We Offer</h2>");
        out.println("        <div class='features-grid'>");
        out.println("            <div class='feature-card'>");
        out.println("                <div class='feature-icon'>🔍</div>");
        out.println("                <h3>Easy Hotel Discovery</h3>");
        out.println("                <p>Browse through 16 carefully selected hotels with detailed information, photos, and real-time availability.</p>");
        out.println("            </div>");
        out.println("            <div class='feature-card'>");
        out.println("                <div class='feature-icon'>💳</div>");
        out.println("                <h3>Secure Online Booking</h3>");
        out.println("                <p>Book your stay with confidence using our secure payment system and instant confirmation.</p>");
        out.println("            </div>");
        out.println("            <div class='feature-card'>");
        out.println("                <div class='feature-icon'>📱</div>");
        out.println("                <h3>Mobile-Friendly</h3>");
        out.println("                <p>Access our system from any device - desktop, tablet, or smartphone - with responsive design.</p>");
        out.println("            </div>");
        out.println("            <div class='feature-card'>");
        out.println("                <div class='feature-icon'>🏢</div>");
        out.println("                <h3>Hotel Management</h3>");
        out.println("                <p>Comprehensive tools for hotel managers to manage reservations, rooms, and staff efficiently.</p>");
        out.println("            </div>");
        out.println("            <div class='feature-card'>");
        out.println("                <div class='feature-icon'>📊</div>");
        out.println("                <h3>Advanced Analytics</h3>");
        out.println("                <p>Detailed reports and insights for hotel owners to optimize their business operations.</p>");
        out.println("            </div>");
        out.println("            <div class='feature-card'>");
        out.println("                <div class='feature-icon'>🎓</div>");
        out.println("                <h3>Academic Excellence</h3>");
        out.println("                <p>Developed as part of Debre Markos University's Advanced Programming course project.</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='hotels-section'>");
        out.println("        <h2>🏨 Partner Hotels</h2>");
        out.println("        <p>We proudly partner with the finest hotels in Debre Markos:</p>");
        out.println("        <div class='hotels-list'>");
        out.println("            <div class='hotel-category'>");
        out.println("                <h3>Luxury Hotels</h3>");
        out.println("                <ul>");
        out.println("                    <li>Gozamen Hotel</li>");
        out.println("                    <li>Paradise Hotel</li>");
        out.println("                    <li>Mulu Eco Lodge</li>");
        out.println("                    <li>Yusas Hotel</li>");
        out.println("                </ul>");
        out.println("            </div>");
        out.println("            <div class='hotel-category'>");
        out.println("                <h3>Business Hotels</h3>");
        out.println("                <ul>");
        out.println("                    <li>Abema Hotel</li>");
        out.println("                    <li>LBS Hotel</li>");
        out.println("                    <li>Tilik Hotel</li>");
        out.println("                    <li>Nubia Hotel</li>");
        out.println("                </ul>");
        out.println("            </div>");
        out.println("            <div class='hotel-category'>");
        out.println("                <h3>Comfort & Value</h3>");
        out.println("                <ul>");
        out.println("                    <li>Shebel Hotel</li>");
        out.println("                    <li>Sewnet Degu Hotel</li>");
        out.println("                    <li>FM International Hotel</li>");
        out.println("                    <li>Tadele Getahun Hotel</li>");
        out.println("                </ul>");
        out.println("            </div>");
        out.println("            <div class='hotel-category'>");
        out.println("                <h3>Budget & Traditional</h3>");
        out.println("                <ul>");
        out.println("                    <li>Menber Pension</li>");
        out.println("                    <li>Tamiru Hotel</li>");
        out.println("                    <li>Terefe and Sinetshay Hotel</li>");
        out.println("                    <li>Inemae Park Hotel</li>");
        out.println("                </ul>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='team-section'>");
        out.println("        <h2>👥 Development Team</h2>");
        out.println("        <p>This system was developed by Information Technology students from Debre Markos University.</p>");
        out.println("        <div class='team-info'>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='contact-section'>");
        out.println("        <h2>📞 Contact Information</h2>");
        out.println("        <div class='contact-info'>");
        out.println("            <div class='contact-item'>");
        out.println("                <h3>📍 Address</h3>");
        out.println("                <p>Debre Markos University</p>");
        out.println("                <p>Information Technology Department</p>");
        out.println("                <p>Debre Markos, Ethiopia</p>");
        out.println("            </div>");
        out.println("            <div class='contact-item'>");
        out.println("                <h3>📧 Email</h3>");
        out.println("                <p>info@dmchotels.com</p>");
        out.println("                <p>yohannistibebu6270@gmail.com</p>");
        out.println("            </div>");
        out.println("            <div class='contact-item'>");
        out.println("                <h3>🌐 Website</h3>");
        out.println("                <p>www.dmchotels.com</p>");
        out.println("                <p>(Coming Soon)</p>");
        out.println("            </div>");
        out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='action-buttons centered'>");
        out.println("        <a href='hotels' class='btn btn-primary'>Explore Hotels</a>");
        if (session.getAttribute("user") == null) {
            out.println("        <a href='register' class='btn'>Create Account</a>");
        }
        out.println("        <a href='final-check' class='btn'>System Features</a>");
        out.println("    </div>");
        
        out.println("</div>");
        printFooter(out);
    }
}