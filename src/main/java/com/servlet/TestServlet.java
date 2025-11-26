package com.servlet;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/test")
public class TestServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        printHeader(out, "Test", request.getSession());
        out.println("<div class='content-container'>");
        out.println("    <h2>System Test</h2>");
        out.println("    <div class='success'>");
        out.println("        <p>If you can see this message, the servlet is working correctly!</p>");
        out.println("        <p>All imports and dependencies should be resolved.</p>");
        out.println("    </div>");
        out.println("    <a href='login' class='btn'>Go to Login</a>");
        out.println("</div>");
        printFooter(out);
    }
}