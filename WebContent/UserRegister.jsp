<%@ page import="javax.servlet.http.Cookie" %>
<%@ page import="Model.RegisterUser" %>
<%@ page import="platform.service.UserService" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1" pageEncoding="ISO-8859-1"%>
<%@ page errorPage="Error.jsp" %>
<!DOCTYPE html>
<html>
<head>
    <meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
    <title>User Registration</title>
</head>
<body>
<%
    String firstName = request.getParameter("first_name");
    String lastName = request.getParameter("last_name");
    String email = request.getParameter("email");
    String password = request.getParameter("password");

    if (firstName == null || lastName == null || email == null || password == null) {
        response.sendRedirect("sign_up.jsp");
        return;
    }

    try {
        UserService userService = new UserService();
        RegisterUser user = userService.register(new RegisterUser(firstName, lastName, email, password));
        session.setAttribute("email", user.getEmail());
        session.setAttribute("userId", user.getId());
        Cookie c = new Cookie("email", email);
        response.addCookie(c);
        response.sendRedirect("explore_events.jsp");
    } catch (IllegalStateException duplicate) {
        response.sendRedirect("sign_up.jsp?error=Email%20already%20exists");
    }
%>
</body></html>
