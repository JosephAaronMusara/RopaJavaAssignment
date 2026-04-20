<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html>

        <head>
            <title>Admin - Products</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
        </head>

        <body>
            <%@ include file="/WEB-INF/views/common/header.jspf" %>
                <div class="container">
                    <h2>Admin Product Management</h2>

                    <c:if test="${not empty param.msg}">
                        <div class="alert success">${param.msg}</div>
                    </c:if>

                    <c:if test="${not empty param.error}">
                        <div class="alert error">${param.error}</div>
                    </c:if>

                    <p>
                        <a class="btn btn-primary"
                            href="${pageContext.request.contextPath}/admin/products?action=new">Add
                            New Product</a>
                    </p>

                    <table class="table">
                        <thead>
                            <tr>
                                <th>ID</th>
                                <th>Name</th>
                                <th>Description</th>
                                <th>Price</th>
                                <th>Stock</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="product" items="${products}">
                                <tr>
                                    <td>${product.id}</td>
                                    <td>${product.name}</td>
                                    <td>${product.description}</td>
                                    <td>${product.price}</td>
                                    <td>${product.stock}</td>
                                    <td>
                                        <a class="btn btn-warning"
                                            href="${pageContext.request.contextPath}/admin/products?action=edit&id=${product.id}">Edit</a>
                                        <form class="inline-form"
                                            action="${pageContext.request.contextPath}/admin/products" method="post">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${product.id}">
                                            <button class="btn btn-danger" type="submit"
                                                onclick="return confirm('Delete this product?')">Delete</button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
        </body>

        </html>