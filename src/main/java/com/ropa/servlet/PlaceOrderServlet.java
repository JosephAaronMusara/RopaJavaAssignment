package com.ropa.servlet;

import com.ropa.dao.OrderDAO;
import com.ropa.model.CartItem;
import com.ropa.model.OrderItem;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet("/order/place")
public class PlaceOrderServlet extends HttpServlet {
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String customerName = request.getParameter("customerName");
        if (customerName == null || customerName.isBlank()) {
            response.sendRedirect(request.getContextPath() + "/cart?error=Customer+name+is+required");
            return;
        }

        HttpSession session = request.getSession();
        @SuppressWarnings("unchecked")
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart == null || cart.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/cart?error=Cart+is+empty");
            return;
        }

        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cart.values()) {
            OrderItem item = new OrderItem(
                    cartItem.getProduct().getId(),
                    cartItem.getQuantity(),
                    cartItem.getProduct().getPrice()
            );
            orderItems.add(item);
        }

        try {
            int orderId = orderDAO.createOrder(customerName.trim(), orderItems);
            session.removeAttribute("cart");
            response.sendRedirect(request.getContextPath() + "/products?msg=Order+placed+successfully.+Order+ID:+" + orderId);
        } catch (SQLException e) {
            response.sendRedirect(request.getContextPath() + "/cart?error=" + encodeError(e.getMessage()));
        }
    }

    private String encodeError(String message) {
        if (message == null) {
            return "Failed+to+place+order";
        }
        return message.replace(" ", "+");
    }
}
