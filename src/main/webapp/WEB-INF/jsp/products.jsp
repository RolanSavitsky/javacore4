<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.hopik.app.model.Product" %>

<html>
<head>
    <title>Medicines</title>
</head>
<body>

<h2>Medicines</h2>

<a href="/add-medicine">Add Medicine</a>
<a href="/logout">Logout</a>

<br/><br/>

<%
    String error = (String) request.getAttribute("errorMessage");
    if (error != null) {
%>
<p style="color:red;"><%= error %></p>
<%
    }
%>

<table border="1">
    <tr>
        <th>ID</th>
        <th>Name</th>
        <th>Price</th>
        <th>Stock</th>
        <th>Actions</th>
    </tr>

    <%
        List<Product> list = (List<Product>) request.getAttribute("medicines");

        if (list != null) {
            for (Product m : list) {
    %>

    <tr>
        <td><%= m.getId() %></td>
        <td><%= m.getName() %></td>
        <td><%= m.getPrice() %></td>
        <td><%= m.getQuantity() %></td>
        <td>
            <a href="/edit-medicine?id=<%=m.getId()%>">Edit</a>
            <a href="/delete-medicine?id=<%=m.getId()%>">Delete</a>
        </td>
    </tr>

    <%
            }
        }
    %>

</table>

</body>
</html>