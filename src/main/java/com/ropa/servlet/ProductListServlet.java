package com.ropa.servlet;

import com.ropa.dao.ProductDAO;
import com.ropa.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/products")
public class ProductListServlet extends HttpServlet {
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            List<Product> products = productDAO.findAll();
            request.setAttribute("products", products);
            request.getRequestDispatcher("/WEB-INF/views/user/product-list.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Unable to load products", e);
        }
    }
}
