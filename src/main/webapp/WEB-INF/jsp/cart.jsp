<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Корзина</title>
</head>
<body>
<h2>Корзина</h2>
<a href="${pageContext.request.contextPath}/products">← Назад к товарам</a>

<c:choose>
    <c:when test="${empty cartItems}">
        <p>Корзина пуста</p>
    </c:when>
    <c:otherwise>
        <table border="1">
            <tr>
                <th>Название</th>
                <th>Цена</th>
                <th>Количество</th>
                <th>Сумма</th>
            </tr>
            <c:forEach var="item" items="${cartItems}">
                <tr>
                    <td>${item.product.name}</td>
                    <td>${item.product.price}</td>
                    <td>${item.quantity}</td>
                    <td>${item.totalPrice}</td>
                    <td>
                        <form method="post" action="${pageContext.request.contextPath}/cart/remove">
                            <input type="hidden" name="productId" value="${item.product.id}"/>
                            <button type="submit">Убрать</button>
                        </form>
                    </td>
                </tr>
            </c:forEach>
        </table>
        <p><strong>Итого: ${total}</strong></p>
    </c:otherwise>
</c:choose>
</body>
</html>