<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html>

        <head>
            <title>Shopping Cart</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
        </head>

        <body>
            <%@ include file="/WEB-INF/views/common/header.jspf" %>
                <div class="container">
                    <h2>Your Cart</h2>

                    <c:if test="${not empty param.msg}">
                        <div class="alert success">${param.msg}</div>
                    </c:if>

                    <c:if test="${not empty param.error}">
                        <div class="alert error">${param.error}</div>
                    </c:if>

                    <c:choose>
                        <c:when test="${empty cartItems}">
                            <p>Cart is empty. <a href="${pageContext.request.contextPath}/products">Continue
                                    shopping</a>.
                            </p>
                        </c:when>
                        <c:otherwise>
                            <table class="table">
                                <thead>
                                    <tr>
                                        <th>Product</th>
                                        <th>Price</th>
                                        <th>Quantity</th>
                                        <th>Subtotal</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="item" items="${cartItems}">
                                        <tr>
                                            <td>${item.product.name}</td>
                                            <td>${item.product.price}</td>
                                            <td>
                                                <form class="inline-form"
                                                    action="${pageContext.request.contextPath}/cart" method="post">
                                                    <input type="hidden" name="action" value="update">
                                                    <input type="hidden" name="productId" value="${item.product.id}">
                                                    <input type="number" name="quantity" min="1"
                                                        value="${item.quantity}" required>
                                                    <button class="btn btn-warning" type="submit">Update</button>
                                                </form>
                                            </td>
                                            <td>${item.subtotal}</td>
                                            <td>
                                                <form class="inline-form"
                                                    action="${pageContext.request.contextPath}/cart" method="post">
                                                    <input type="hidden" name="action" value="remove">
                                                    <input type="hidden" name="productId" value="${item.product.id}">
                                                    <button class="btn btn-danger" type="submit">Remove</button>
                                                </form>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>

                            <p><strong>Total:</strong> ${cartTotal}</p>

                            <form action="${pageContext.request.contextPath}/order/place" method="post">
                                <div class="field">
                                    <label>Customer Name</label>
                                    <input type="text" name="customerName" required>
                                </div>
                                <button class="btn btn-primary" type="submit">Place Order</button>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </div>
        </body>

        </html>