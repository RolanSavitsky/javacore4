<%@ page contentType="text/html;charset=UTF-8" %>

<html>
<head>
    <title>Login</title>
</head>
<body>

<h2>Login</h2>

<% String error = (String) request.getAttribute("errorMessage"); %>
<% if (error != null) { %>
<p style="color:red;"><%= error %></p>
<% } %>

<form method="post" action="/login">
    Email: <input type="text" name="email" /><br/>
    Password: <input type="password" name="password" /><br/>
    <button type="submit">Login</button>
</form>

<a href="/register">Register</a>

</body>
</html>