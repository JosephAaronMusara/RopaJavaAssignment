package com.ropa.dao;

import com.ropa.model.OrderItem;
import com.ropa.util.DBConnection;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

public class OrderDAO {
    private static final String INSERT_ORDER_SQL = "INSERT INTO orders (customer_name, total_amount, order_date) VALUES (?, ?, NOW())";
    private static final String INSERT_ORDER_ITEM_SQL = "INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES (?, ?, ?, ?)";
    private static final String UPDATE_STOCK_SQL = "UPDATE products SET stock = stock - ? WHERE id = ? AND stock >= ?";

    public int createOrder(String customerName, List<OrderItem> orderItems) throws SQLException {
        BigDecimal total = orderItems.stream()
                .map(item -> item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                int orderId;
                try (PreparedStatement orderPs = connection.prepareStatement(INSERT_ORDER_SQL, Statement.RETURN_GENERATED_KEYS)) {
                    orderPs.setString(1, customerName);
                    orderPs.setBigDecimal(2, total);
                    orderPs.executeUpdate();

                    try (ResultSet generatedKeys = orderPs.getGeneratedKeys()) {
                        if (!generatedKeys.next()) {
                            throw new SQLException("Failed to create order. No ID returned.");
                        }
                        orderId = generatedKeys.getInt(1);
                    }
                }

                try (PreparedStatement itemPs = connection.prepareStatement(INSERT_ORDER_ITEM_SQL);
                     PreparedStatement stockPs = connection.prepareStatement(UPDATE_STOCK_SQL)) {
                    for (OrderItem item : orderItems) {
                        stockPs.setInt(1, item.getQuantity());
                        stockPs.setInt(2, item.getProductId());
                        stockPs.setInt(3, item.getQuantity());
                        int updatedRows = stockPs.executeUpdate();
                        if (updatedRows == 0) {
                            throw new SQLException("Insufficient stock for product ID: " + item.getProductId());
                        }

                        itemPs.setInt(1, orderId);
                        itemPs.setInt(2, item.getProductId());
                        itemPs.setInt(3, item.getQuantity());
                        itemPs.setBigDecimal(4, item.getUnitPrice());
                        itemPs.addBatch();
                    }
                    itemPs.executeBatch();
                }

                connection.commit();
                return orderId;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
