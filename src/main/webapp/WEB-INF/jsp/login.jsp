<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Login</title>
</head>
<body>
<h2>Вход</h2>

<c:if test="${not empty error}">
    <p style="color:red">${error}</p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/login">
    <label>Email:</label>
    <input type="email" name="email" required/>

    <label>Пароль:</label>
    <input type="password" name="password" required/>

    <button type="submit">Войти</button>
</form>

<a href="${pageContext.request.contextPath}/register">Нет аккаунта? Зарегистрироваться</a>
</body>
</html>