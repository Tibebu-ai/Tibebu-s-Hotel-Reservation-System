package com.servlet;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/designers")
public class DesignersServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        printHeader(out, "Our Designers", session);
        out.println("<div class='content-container'>");
        out.println("    <div class='page-header'>");
        out.println("        <h1>👨‍💻 Project Designers And Their Roles</h1>");
        out.println("        <p>Meet the talented team behind Debre Markos City Hotel Reservation System</p>");
        out.println("    </div>");
        
        out.println("    <div class='designers-grid'>");
        
        // Designer 1
        out.println("        <div class='designer-card'>");
        out.println("            <div class='designer-avatar'>🚀</div>");
        out.println("            <div class='designer-info'>");
        out.println("                <h3>Student ID: 154554</h3>");
        out.println("                <p class='designer-name'>Tibebu Yohannis</p>");
        out.println("                <p class='designer-role'>Lead Developer</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        // Designer 2
        out.println("        <div class='designer-card'>");
        out.println("            <div class='designer-avatar'>🎨</div>");
        out.println("            <div class='designer-info'>");
        out.println("                <h3>Student ID: 153713</h3>");
        out.println("                <p class='designer-name'>Abiot Enyew</p>");
        out.println("                <p class='designer-role'>UI/UX Designer</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        // Designer 3
        out.println("        <div class='designer-card'>");
        out.println("            <div class='designer-avatar'>🔧</div>");
        out.println("            <div class='designer-info'>");
        out.println("                <h3>Student ID: 154073</h3>");
        out.println("                <p class='designer-name'>Ewnetu Alemu</p>");
        out.println("                <p class='designer-role'>Backend Developer</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        // Designer 4
        out.println("        <div class='designer-card'>");
        out.println("            <div class='designer-avatar'>📊</div>");
        out.println("            <div class='designer-info'>");
        out.println("                <h3>Student ID: 153929</h3>");
        out.println("                <p class='designer-name'>Beza Dires</p>");
        out.println("                <p class='designer-role'>Database Architect</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        // Designer 5
        out.println("        <div class='designer-card'>");
        out.println("            <div class='designer-avatar'>🎯</div>");
        out.println("            <div class='designer-info'>");
        out.println("                <h3>Student ID: 154508</h3>");
        out.println("                <p class='designer-name'>Tamrat Abebaw</p>");
        out.println("                <p class='designer-role'>Project Manager</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        // Designer 6
        out.println("        <div class='designer-card'>");
        out.println("            <div class='designer-avatar'>🔍</div>");
        out.println("            <div class='designer-info'>");
        out.println("                <h3>Student ID: 154362</h3>");
        out.println("                <p class='designer-name'>Mulat Genet</p>");
        out.println("                <p class='designer-role'>Quality Assurance</p>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("    </div>");
        
        out.println("    <div class='project-info'>");
        out.println("        <h2>About This Project</h2>");
        out.println("        <div class='info-grid'>");
        out.println("            <div class='info-item'>");
        out.println("                <h3>🎓 Academic Project</h3>");
        out.println("                <p>Debre Markos University</p>");
        out.println("                <p>Information Technology Department</p>");
        out.println("            </div>");
      out.println("        </div>");
        out.println("    </div>");
        
        out.println("    <div class='action-buttons'>");
        out.println("        <a href='contact' class='btn'>📞 Contact Us</a>");
        out.println("        <a href='home' class='btn btn-secondary'>🏠 Back to Home</a>");
        out.println("    </div>");
        
        out.println("</div>");
        printFooter(out);
    }
}