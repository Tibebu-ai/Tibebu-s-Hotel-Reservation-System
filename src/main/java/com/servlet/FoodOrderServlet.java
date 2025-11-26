package com.servlet;
import com.dao.FoodOrderDAO;
import com.dao.ReservationDAO;
import com.model.FoodOrder;
import com.model.Reservation;
import com.model.User;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/food")
public class FoodOrderServlet extends BaseServlet {
    private static final long serialVersionUID = 1L;
    private FoodOrderDAO foodOrderDAO;
    private ReservationDAO reservationDAO;
    
    public void init() throws ServletException {
        foodOrderDAO = new FoodOrderDAO();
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
        
        if ("create".equals(action)) {
            createFoodOrder(out, request, response, session, user, reservation);
        } else if ("view".equals(action)) {
            viewFoodOrders(out, session, reservation);
        } else {
            showFoodMenu(out, session, reservation);
        }
    }
    
    private void showFoodMenu(PrintWriter out, HttpSession session, Reservation reservation) {
        printHeader(out, "Food & Beverage Order", session);
        out.println("<div class='content-container'>");
        out.println("    <h2>Food & Beverage Order</h2>");
        out.println("    <div class='reservation-info'>");
        out.println("        <p><strong>Reservation:</strong> " + reservation.getReservationCode() + "</p>");
        out.println("        <p><strong>Guest:</strong> " + reservation.getCustomerFirstName() + " " + reservation.getCustomerLastName() + "</p>");
        out.println("    </div>");
        
        out.println("    <form method='post' action='food?action=create&reservationId=" + reservation.getReservationId() + "'>");
        out.println("        <div class='menu-category'>");
        out.println("            <h3>🍳 Breakfast</h3>");
        out.println("            <div class='menu-items'>");
        out.println("                <div class='menu-item'>");
        out.println("                    <input type='checkbox' id='breakfast1' name='items' value='Traditional Breakfast:150'>");
        out.println("                    <label for='breakfast1'>Traditional Breakfast - $150</label>");
        out.println("                    <input type='number' name='quantity_breakfast1' min='0' max='10' value='0' style='width: 60px; margin-left: 10px;'>");
        out.println("                </div>");
        out.println("                <div class='menu-item'>");
        out.println("                    <input type='checkbox' id='breakfast2' name='items' value='Continental Breakfast:120'>");
        out.println("                    <label for='breakfast2'>Continental Breakfast - $120</label>");
        out.println("                    <input type='number' name='quantity_breakfast2' min='0' max='10' value='0' style='width: 60px; margin-left: 10px;'>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='menu-category'>");
        out.println("            <h3>🍝 Lunch & Dinner</h3>");
        out.println("            <div class='menu-items'>");
        out.println("                <div class='menu-item'>");
        out.println("                    <input type='checkbox' id='lunch1' name='items' value='Doro Wat:200'>");
        out.println("                    <label for='lunch1'>Doro Wat - $200</label>");
        out.println("                    <input type='number' name='quantity_lunch1' min='0' max='10' value='0' style='width: 60px; margin-left: 10px;'>");
        out.println("                </div>");
        out.println("                <div class='menu-item'>");
        out.println("                    <input type='checkbox' id='lunch2' name='items' value='Kitfo:180'>");
        out.println("                    <label for='lunch2'>Kitfo - $180</label>");
        out.println("                    <input type='number' name='quantity_lunch2' min='0' max='10' value='0' style='width: 60px; margin-left: 10px;'>");
        out.println("                </div>");
        out.println("                <div class='menu-item'>");
        out.println("                    <input type='checkbox' id='lunch3' name='items' value='Tibs:170'>");
        out.println("                    <label for='lunch3'>Tibs - $170</label>");
        out.println("                    <input type='number' name='quantity_lunch3' min='0' max='10' value='0' style='width: 60px; margin-left: 10px;'>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='menu-category'>");
        out.println("            <h3>🥤 Beverages</h3>");
        out.println("            <div class='menu-items'>");
        out.println("                <div class='menu-item'>");
        out.println("                    <input type='checkbox' id='beverage1' name='items' value='Coffee:50'>");
        out.println("                    <label for='beverage1'>Coffee - $50</label>");
        out.println("                    <input type='number' name='quantity_beverage1' min='0' max='10' value='0' style='width: 60px; margin-left: 10px;'>");
        out.println("                </div>");
        out.println("                <div class='menu-item'>");
        out.println("                    <input type='checkbox' id='beverage2' name='items' value='Tea:40'>");
        out.println("                    <label for='beverage2'>Tea - $40</label>");
        out.println("                    <input type='number' name='quantity_beverage2' min='0' max='10' value='0' style='width: 60px; margin-left: 10px;'>");
        out.println("                </div>");
        out.println("                <div class='menu-item'>");
        out.println("                    <input type='checkbox' id='beverage3' name='items' value='Fresh Juice:80'>");
        out.println("                    <label for='beverage3'>Fresh Juice - $80</label>");
        out.println("                    <input type='number' name='quantity_beverage3' min='0' max='10' value='0' style='width: 60px; margin-left: 10px;'>");
        out.println("                </div>");
        out.println("            </div>");
        out.println("        </div>");
        
        out.println("        <div class='form-group'>");
        out.println("            <label for='orderType'>Order Type</label>");
        out.println("            <select id='orderType' name='orderType' required>");
        out.println("                <option value='breakfast'>Breakfast</option>");
        out.println("                <option value='lunch'>Lunch</option>");
        out.println("                <option value='dinner'>Dinner</option>");
        out.println("                <option value='snack'>Snack</option>");
        out.println("                <option value='beverage'>Beverage Only</option>");
        out.println("            </select>");
        out.println("        </div>");
        
        out.println("        <div class='form-group'>");
        out.println("            <label for='specialInstructions'>Special Instructions</label>");
        out.println("            <textarea id='specialInstructions' name='specialInstructions' rows='3' placeholder='Any special requests or dietary restrictions'></textarea>");
        out.println("        </div>");
        
        out.println("        <div class='order-summary'>");
        out.println("            <h3>Order Summary</h3>");
        out.println("            <p>Total: $<span id='orderTotal'>0.00</span></p>");
        out.println("        </div>");
        
        out.println("        <button type='submit'>Place Order</button>");
        out.println("        <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn btn-secondary'>Back to Reservation</a>");
        out.println("    </form>");
        out.println("</div>");
        printFooter(out);
    }
    
    private void createFoodOrder(PrintWriter out, HttpServletRequest request, HttpServletResponse response, 
                                HttpSession session, User user, Reservation reservation) throws IOException {
        try {
            String orderType = request.getParameter("orderType");
            String specialInstructions = request.getParameter("specialInstructions");
            String[] selectedItems = request.getParameterValues("items");
            
            if (selectedItems == null || selectedItems.length == 0) {
                printHeader(out, "Order Error", session);
                out.println("<div class='content-container'>");
                out.println("    <div class='error'>");
                out.println("        <h2>No Items Selected</h2>");
                out.println("        <p>Please select at least one item to place an order.</p>");
                out.println("        <a href='food?reservationId=" + reservation.getReservationId() + "' class='btn'>Back to Menu</a>");
                out.println("    </div>");
                out.println("</div>");
                printFooter(out);
                return;
            }
            
            // Calculate total amount and prepare order details
            double totalAmount = 0;
            StringBuilder orderDetails = new StringBuilder();
            orderDetails.append("[");
            
            for (String item : selectedItems) {
                String[] parts = item.split(":");
                if (parts.length == 2) {
                    String itemName = parts[0];
                    double itemPrice = Double.parseDouble(parts[1]);
                    String quantityParam = "quantity_" + itemName.toLowerCase().replace(" ", "");
                    int quantity = Integer.parseInt(request.getParameter(quantityParam));
                    
                    if (quantity > 0) {
                        double itemTotal = itemPrice * quantity;
                        totalAmount += itemTotal;
                        
                        if (orderDetails.length() > 1) {
                            orderDetails.append(",");
                        }
                        orderDetails.append("{\"item\":\"").append(itemName)
                                   .append("\",\"price\":").append(itemPrice)
                                   .append(",\"quantity\":").append(quantity)
                                   .append(",\"total\":").append(itemTotal)
                                   .append("}");
                    }
                }
            }
            orderDetails.append("]");
            
            FoodOrder foodOrder = new FoodOrder();
            foodOrder.setReservationId(reservation.getReservationId());
            foodOrder.setOrderType(orderType);
            foodOrder.setOrderDetails(orderDetails.toString());
            foodOrder.setTotalAmount(totalAmount);
            foodOrder.setSpecialInstructions(specialInstructions);
            foodOrder.setOrderStatus("ordered");
            
            boolean success = foodOrderDAO.createFoodOrder(foodOrder);
            
            printHeader(out, "Order Result", session);
            out.println("<div class='content-container'>");
            if (success) {
                out.println("    <div class='success'>");
                out.println("        <h2>Order Placed Successfully!</h2>");
                out.println("        <p>Your food order has been placed and will be prepared soon.</p>");
                out.println("        <p><strong>Order Code:</strong> " + foodOrder.getOrderCode() + "</p>");
                out.println("        <p><strong>Total Amount:</strong> $" + totalAmount + "</p>");
                out.println("        <div class='action-buttons'>");
                out.println("            <a href='food?action=view&reservationId=" + reservation.getReservationId() + "' class='btn'>View Orders</a>");
                out.println("            <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn'>Back to Reservation</a>");
                out.println("        </div>");
                out.println("    </div>");
            } else {
                out.println("    <div class='error'>");
                out.println("        <h2>Order Failed</h2>");
                out.println("        <p>Sorry, there was an error placing your order. Please try again.</p>");
                out.println("        <a href='food?reservationId=" + reservation.getReservationId() + "' class='btn'>Try Again</a>");
                out.println("    </div>");
            }
            out.println("</div>");
            printFooter(out);
            
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("food?reservationId=" + reservation.getReservationId());
        }
    }
    
    private void viewFoodOrders(PrintWriter out, HttpSession session, Reservation reservation) {
        printHeader(out, "Food Orders", session);
        out.println("<div class='content-container'>");
        out.println("    <h2>Food Orders for Reservation " + reservation.getReservationCode() + "</h2>");
        
        // This would be implemented in FoodOrderDAO
        // List<FoodOrder> orders = foodOrderDAO.getOrdersByReservation(reservation.getReservationId());
        
        out.println("    <div class='info'>");
        out.println("        <p>Food order history will be displayed here.</p>");
        out.println("        <p>This feature is currently under development.</p>");
        out.println("    </div>");
        
        out.println("    <div class='action-buttons'>");
        out.println("        <a href='food?reservationId=" + reservation.getReservationId() + "' class='btn'>Place New Order</a>");
        out.println("        <a href='reservations?action=view&id=" + reservation.getReservationId() + "' class='btn'>Back to Reservation</a>");
        out.println("    </div>");
        out.println("</div>");
        printFooter(out);
    }
}
