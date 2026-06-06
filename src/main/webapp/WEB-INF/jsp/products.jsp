<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Товары</title>
</head>
<body>
<h2>Список товаров</h2>

<c:if test="${not empty sessionScope.cartError}">
    <p style="color:red">${sessionScope.cartError}</p>
    <c:remove var="cartError" scope="session"/>
</c:if>

<p>Привет, ${sessionScope.user.name}!</p>
<div><a href="${pageContext.request.contextPath}/logout">Выйти</a></div>
<div><a href="${pageContext.request.contextPath}/cart">Корзина</a></div>

<c:if test="${not empty error}">
    <p style="color:red">${error}</p>
</c:if>

<c:choose>
    <c:when test="${empty products}">
        <p>Товаров нет</p>
    </c:when>
    <c:otherwise>
        <table border="1">
            <tr>
                <th>Название</th>
                <th>Цена</th>
                <th>Количество</th>
            </tr>

            <c:forEach var="product" items="${products}">
                <tr>
                    <td>${product.name}</td>
                    <td>${product.price}</td>
                    <td>${product.quantity}</td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/cart/add">
                            <input type="hidden" name="productId" value="${product.id}"/>
                            <button type="submit">В корзину</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
    </c:otherwise>
</c:choose>
</body>
</html>