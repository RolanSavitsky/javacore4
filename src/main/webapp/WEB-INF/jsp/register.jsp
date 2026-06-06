<%@ page contentType="text/html;charset=UTF-8" %>

<html>
<head>
    <title>Register</title>
</head>
<body>

<h2>Register</h2>

<% String error = (String) request.getAttribute("errorMessage"); %>
<% if (error != null) { %>
<p style="color:red;"><%= error %></p>
<% } %>

<form method="post" action="/register">
    Name: <input type="text" name="name" /><br/>
    Email: <input type="text" name="email" /><br/>
    Password: <input type="password" name="password" /><br/>
    <button type="submit">Register</button>
</form>

<a href="/login">Login</a>

</body>
</html>