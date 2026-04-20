package com.ropa.servlet;

import com.ropa.dao.ProductDAO;
import com.ropa.model.Product;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/admin/products")
public class AdminProductServlet extends HttpServlet {
    private final ProductDAO productDAO = new ProductDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            action = "list";
        }

        try {
            switch (action) {
                case "new":
                    request.setAttribute("product", new Product());
                    request.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(request, response);
                    break;
                case "edit":
                    int editId = Integer.parseInt(request.getParameter("id"));
                    Product existing = productDAO.findById(editId);
                    if (existing == null) {
                        response.sendRedirect(request.getContextPath() + "/admin/products?error=Product+not+found");
                        return;
                    }
                    request.setAttribute("product", existing);
                    request.getRequestDispatcher("/WEB-INF/views/admin/product-form.jsp").forward(request, response);
                    break;
                default:
                    List<Product> products = productDAO.findAll();
                    request.setAttribute("products", products);
                    request.getRequestDispatcher("/WEB-INF/views/admin/product-list.jsp").forward(request, response);
                    break;
            }
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException("Failed to load admin product page", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getParameter("action");
        if (action == null) {
            response.sendRedirect(request.getContextPath() + "/admin/products");
            return;
        }

        try {
            switch (action) {
                case "save":
                    Product product = buildProductFromRequest(request);
                    if (product.getId() > 0) {
                        productDAO.update(product);
                    } else {
                        productDAO.insert(product);
                    }
                    response.sendRedirect(request.getContextPath() + "/admin/products?msg=Saved");
                    break;
                case "delete":
                    int id = Integer.parseInt(request.getParameter("id"));
                    productDAO.delete(id);
                    response.sendRedirect(request.getContextPath() + "/admin/products?msg=Deleted");
                    break;
                default:
                    response.sendRedirect(request.getContextPath() + "/admin/products");
                    break;
            }
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException("Failed to process admin product action", e);
        }
    }

    private Product buildProductFromRequest(HttpServletRequest request) {
        Product product = new Product();

        String idParam = request.getParameter("id");
        if (idParam != null && !idParam.isBlank()) {
            product.setId(Integer.parseInt(idParam));
        }

        product.setName(request.getParameter("name"));
        product.setDescription(request.getParameter("description"));
        product.setPrice(new BigDecimal(request.getParameter("price")));
        product.setStock(Integer.parseInt(request.getParameter("stock")));
        return product;
    }
}
