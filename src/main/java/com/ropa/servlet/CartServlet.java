package com.ropa.servlet;

import com.ropa.dao.ProductDAO;
import com.ropa.model.CartItem;
import com.ropa.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        Map<Integer, CartItem> cart = getCart(request.getSession());
        request.setAttribute("cartItems", cart.values());
        request.setAttribute("cartTotal", calculateTotal(cart.values()));
        request.getRequestDispatcher("/WEB-INF/views/user/cart.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/cart");
            return;
        }

        Map<Integer, CartItem> cart = getCart(request.getSession());

        try {
            switch (action) {
                case "add":
                    addToCart(request, cart);
                    response.sendRedirect(request.getContextPath() + "/products?msg=Added+to+cart");
                    break;
                case "update":
                    updateItem(request, cart);
                    response.sendRedirect(request.getContextPath() + "/cart?msg=Updated");
                    break;
                case "remove":
                    removeItem(request, cart);
                    response.sendRedirect(request.getContextPath() + "/cart?msg=Removed");
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/cart");
                    break;
            }
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException("Unable to process cart action", e);
        }
    }

    private void addToCart(HttpServletRequest request, Map<Integer, CartItem> cart) throws SQLException {
        int productId = Integer.parseInt(request.getParameter("productId"));
        int quantity = Integer.parseInt(request.getParameter("quantity"));

        Product product = productDAO.findById(productId);
        if (product == null || quantity <= 0) {
            return;
        }

        CartItem existing = cart.get(productId);
        if (existing == null) {
            cart.put(productId, new CartItem(product, quantity));
        } else {
            existing.setQuantity(existing.getQuantity() + quantity);
        }
    }

    private void updateItem(HttpServletRequest request, Map<Integer, CartItem> cart) {
        int productId = Integer.parseInt(request.getParameter("productId"));
        int quantity = Integer.parseInt(request.getParameter("quantity"));

        if (quantity <= 0) {
            cart.remove(productId);
            return;
        }

        CartItem existing = cart.get(productId);
        if (existing != null) {
            existing.setQuantity(quantity);
        }
    }

    private void removeItem(HttpServletRequest request, Map<Integer, CartItem> cart) {
        int productId = Integer.parseInt(request.getParameter("productId"));
        cart.remove(productId);
    }

    @SuppressWarnings("unchecked")
    private Map<Integer, CartItem> getCart(HttpSession session) {
        Object cartObj = session.getAttribute("cart");
        if (cartObj == null) {
            Map<Integer, CartItem> cart = new LinkedHashMap<>();
            session.setAttribute("cart", cart);
            return cart;
        }
        return (Map<Integer, CartItem>) cartObj;
    }

    private BigDecimal calculateTotal(Collection<CartItem> items) {
        return items.stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
