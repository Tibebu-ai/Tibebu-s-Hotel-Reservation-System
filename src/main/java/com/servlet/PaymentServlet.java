package com.servlet;
import com.dao.ReservationDAO;
import com.model.Reservation;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/payment")
public class PaymentServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private ReservationDAO reservationDAO;
    
    public void init() throws ServletException {
        reservationDAO = new ReservationDAO();
    }
    
    protected void service(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        HttpSession session = request.getSession();
        
        User user = (User) session.getAttribute("user");
        if (user == null) {
            response.sendRedirect("login");
            return;
        }
        
        String action = request.getParameter("action");
        String reservationIdParam = request.getParameter("reservationId");
        
        if (reservationIdParam == null || reservationIdParam.isEmpty()) {
            response.sendRedirect("reservations");
            return;
        }
        
        int reservationId = Integer.parseInt(reservationIdParam);
        Reservation reservation = reservationDAO.getReservationById(reservationId);
        
        if (reservation == null) {
            response.sendRedirect("reservations");
            return;
        }
        
        if ("process".equals(action)) {
            processPayment(out, request, response, session, user, reservation);
        } else {
            showPaymentForm(out, session, reservation);
        }
    }
    
    private void showPaymentForm(PrintWriter out, HttpSession session, Reservation reservation) {
        printHeader(out, "Make Payment", session);
        out.println("<div class='content-container'>");
        out.println("    <h2>Complete Your Reservation</h2>");
        out.println("    <div class='payment-summary'>");
        out.println("        <h3>Reservation Details</h3>");
        out.println("        <p><strong>Reservation Code:</strong> " + reservation.getReservationCode() + "</p>");
        out.println("        <p><strong>Guest:</strong> " + reservation.getCustomerFirstName() + " " + reservation.getCustomerLastName() + "</p>");
        out.println("        <p><strong>Stay:</strong> " + reservation.getCheckInDate() + " to " + reservation.getCheckOutDate() + "</p>");
        out.println("        <p><strong>Total Amount:</strong> $" + reservation.getFinalAmount() + "</p>");
        out.println("    </div>");
        
        out.println("    <form method='post' action='payment?action=process&reservationId=" + reservation.getReservationId() + "' onsubmit='return validatePaymentForm()'>");
        out.println("        <div class='form-group'>");
        out.println("            <label for='paymentMethod'>Payment Method *</label>");
        out.println("            <select id='paymentMethod' name='paymentMethod' required>");
        out.println("                <option value=''>Select payment method</option>");
        out.println("                <option value='cash'>Cash</option>");
        out.println("                <option value='card'>Credit/Debit Card</option>");
        out.println("                <option value='bank_transfer'>Bank Transfer</option>");
        out.println("                <option value='mobile_money'>Mobile Money</option>");
        out.println("            </select>");
        out.println("        </div>");
        
        out.println("        <div id='cardDetails' style='display: none;'>");
        out.println("            <div class='form-group'>");
        out.println("                <label for='cardNumber'>Card Number</label>");
        out.println("                <input type='text' id='cardNumber' name='cardNumber' placeholder='1234 5678 9012 3456'>");
        out.println("            </div>");
        out.println("            <div class='form-row'>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='expiryDate'>Expiry Date</label>");
        out.println("                    <input type='text' id='expiryDate' name='expiryDate' placeholder='MM/YY'>");
        out.println("                </div>");
        out.println("                <div class='form-group'>");
        out.println("                    <label for='cvv'>CVV</label>");
        out.println("                    <input type='text' id='cvv' name='cvv' placeholder='123'>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='form-group'>");
        out.println("            <label for='transactionId'>Transaction ID (if any)</label>");
        out.println("            <input type='text' id='transactionId' name='transactionId'>");
        out.println("        </div>");
        
        out.println("        <div class='form-group'>");
        out.println("            <label for='receiptNumber'>Receipt Number (if any)</label>");
        out.println("            <input type='text' id='receiptNumber' name='receiptNumber'>");
        out.println("        </div>");
        
        out.println("        <div class='form-group'>");
        out.println("            <label for='paymentNotes'>Payment Notes</label>");
        out.println("            <textarea id='paymentNotes' name='paymentNotes' rows='3' placeholder='Any additional payment information'></textarea>");
        out.println("        </div>");
        
        out.println("        <button type='submit'>Complete Payment</button>");
        out.println("        <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn btn-secondary'>Cancel</a>");
        out.println("    </form>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void processPayment(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                               HttpSession session, User user, Reservation reservation) throws IOException {
        try {
            String paymentMethod = request.getParameter("paymentMethod");
            String transactionId = request.getParameter("transactionId");
            String receiptNumber = request.getParameter("receiptNumber");
            String paymentNotes = request.getParameter("paymentNotes");
            
            // Update reservation with payment information
            reservation.setPaymentMethod(paymentMethod);
            reservation.setPaymentStatus("paid");
            reservation.setAmountPaid(reservation.getFinalAmount());
            reservation.setTransactionId(transactionId);
            reservation.setReceiptNumber(receiptNumber);
            reservation.setPaymentNotes(paymentNotes);
            reservation.setStatus("confirmed");
            
            boolean success = reservationDAO.updatePayment(reservation);
            
            printHeader(out, "Payment Result", session);
            out.println("<div class='content-container'>");
            if (success) {
                out.println("    <div class='success'>");
                out.println("        <h2>Payment Successful!</h2>");
                out.println("        <p>Your payment has been processed successfully.</p>");
                out.println("        <p><strong>Reservation Code:</strong> " + reservation.getReservationCode() + "</p>");
                out.println("        <p><strong>Amount Paid:</strong> $" + reservation.getFinalAmount() + "</p>");
                out.println("        <p><strong>Payment Method:</strong> " + paymentMethod + "</p>");
                out.println("        <div class='action-buttons'>");
                out.println("            <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn'>View Reservation</a>");
                out.println("            <a href='food?action=order&reservationId=" + reservation.getReservationId() + "' class='btn'>Order Food & Drinks</a>");
                out.println("            <a href='reservations' class='btn'>My Reservations</a>");
                out.println("        </div>");
                out.println("    </div>");
            } else {
                out.println("    <div class='error'>");
                out.println("        <h2>Payment Failed</h2>");
                out.println("        <p>Sorry, there was an error processing your payment. Please try again.</p>");
                out.println("        <a href='payment?reservationId=" + reservation.getReservationId() + "' class='btn'>Try Again</a>");
                out.println("    </div>");
            }
            out.println("</div>");
            printFooter(out);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("payment?reservationId=" + reservation.getReservationId());
        }
    }
}