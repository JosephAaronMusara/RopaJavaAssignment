<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html>

        <head>
            <title>Admin - Product Form</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
        </head>

        <body>
            <%@ include file="/WEB-INF/views/common/header.jspf" %>
                <div class="container">
                    <h2>
                        <c:choose>
                            <c:when test="${product.id > 0}">Edit Product</c:when>
                            <c:otherwise>Add Product</c:otherwise>
                        </c:choose>
                    </h2>

                    <form action="${pageContext.request.contextPath}/admin/products" method="post">
                        <input type="hidden" name="action" value="save">
                        <input type="hidden" name="id" value="${product.id}">

                        <div class="field">
                            <label>Name</label>
                            <input type="text" name="name" value="${product.name}" required>
                        </div>

                        <div class="field">
                            <label>Description</label>
                            <textarea name="description" rows="4" required>${product.description}</textarea>
                        </div>

                        <div class="field">
                            <label>Price</label>
                            <input type="number" step="0.01" min="0" name="price" value="${product.price}" required>
                        </div>

                        <div class="field">
                            <label>Stock</label>
                            <input type="number" min="0" name="stock" value="${product.stock}" required>
                        </div>

                        <div class="actions">
                            <button class="btn btn-primary" type="submit">Save</button>
                            <a class="btn btn-secondary"
                                href="${pageContext.request.contextPath}/admin/products">Cancel</a>
                        </div>
                    </form>
                </div>
        </body>

        </html>