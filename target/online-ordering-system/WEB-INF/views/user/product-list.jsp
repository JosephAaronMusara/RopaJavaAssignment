<%@ page contentType="text/html;charset=UTF-8" %>
    <%@ taglib prefix="c" uri="jakarta.tags.core" %>
        <!DOCTYPE html>
        <html>

        <head>
            <title>Products</title>
            <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
        </head>

        <body>
            <%@ include file="/WEB-INF/views/common/header.jspf" %>
                <div class="container">
                    <h2>Available Products</h2>

                    <c:if test="${not empty param.msg}">
                        <div class="alert success">${param.msg}</div>
                    </c:if>

                    <c:if test="${not empty param.error}">
                        <div class="alert error">${param.error}</div>
                    </c:if>

                    <div class="grid">
                        <c:forEach var="product" items="${products}">
                            <div class="card">
                                <h3>${product.name}</h3>
                                <p>${product.description}</p>
                                <p><strong>Price:</strong> ${product.price}</p>
                                <p><strong>Stock:</strong> ${product.stock}</p>

                                <form action="${pageContext.request.contextPath}/cart" method="post">
                                    <input type="hidden" name="action" value="add">
                                    <input type="hidden" name="productId" value="${product.id}">
                                    <div class="field">
                                        <label>Quantity</label>
                                        <input type="number" name="quantity" value="1" min="1" max="${product.stock}"
                                            required>
                                    </div>
                                    <button class="btn btn-primary" type="submit">Add to Cart</button>
                                </form>
                            </div>
                        </c:forEach>
                    </div>
                </div>
        </body>

        </html>