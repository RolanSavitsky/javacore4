<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html>
<head>
    <title>Register</title>
</head>
<body>
<h2>Регистрация</h2>

<c:if test="${not empty error}">
    <p style="color:red">${error}</p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/register">
    <label>Имя:</label>
    <input type="text" name="name" required/>

    <label>Email:</label>
    <input type="email" name="email" required/>

    <label>Пароль:</label>
    <input type="password" name="password" required/>

    <button type="submit">Зарегистрироваться</button>
</form>

<a href="${pageContext.request.contextPath}/login">Уже есть аккаунт? Войти</a>
</body>
</html>