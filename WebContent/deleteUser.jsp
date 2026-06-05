<%@ page import="javax.servlet.http.Cookie" %>
<%@ page import="platform.service.UserService" %>
<%@ page errorPage="Error.jsp" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Delete User</title>
</head>
<body>
<%
    String email = (String) session.getAttribute("email");
    if (email == null) {
        response.sendRedirect("sign_up.jsp");
        return;
    }

    int id = Integer.parseInt(request.getParameter("id"));
    new UserService().deleteUser(id);
    response.sendRedirect("my_organisation_dashboard_my_user.jsp");
%>
</body>
</html>
