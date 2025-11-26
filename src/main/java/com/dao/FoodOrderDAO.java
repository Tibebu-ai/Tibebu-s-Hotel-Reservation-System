package com.dao;
import com.model.FoodOrder;
import com.util.DatabaseConnection;
import java.sql.*;

public class FoodOrderDAO {
    
    public boolean createFoodOrder(FoodOrder foodOrder) {
        String sql = "INSERT INTO food_orders (order_code, reservation_id, order_type, order_details, " +
                    "total_amount, special_instructions, order_status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            String orderCode = generateOrderCode();
            
            stmt.setString(1, orderCode);
            stmt.setInt(2, foodOrder.getReservationId());
            stmt.setString(3, foodOrder.getOrderType());
            stmt.setString(4, foodOrder.getOrderDetails());
            stmt.setDouble(5, foodOrder.getTotalAmount());
            stmt.setString(6, foodOrder.getSpecialInstructions());
            stmt.setString(7, foodOrder.getOrderStatus());
            
            int affectedRows = stmt.executeUpdate();
            
            if (affectedRows > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        foodOrder.setOrderId(generatedKeys.getInt(1));
                        foodOrder.setOrderCode(orderCode);
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Error creating food order: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
    
    private String generateOrderCode() {
        return "FOD" + System.currentTimeMillis();
    }
}