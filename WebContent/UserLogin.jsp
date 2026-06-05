<%@ page import="javax.servlet.http.Cookie" %>
<%@ page import="Model.RegisterUser" %>
<%@ page import="platform.service.UserService" %>
<%@ page errorPage="Error.jsp" %>
<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title>Login</title>
</head>
<body>
<%
    String email = request.getParameter("email");
    String password = request.getParameter("password");

    if (email == null || password == null) {
        response.sendRedirect("sign_in.jsp");
        return;
    }

    if ("admin@gmail.com".equals(email) && "admin".equals(password)) {
        Cookie c = new Cookie("email", email);
        response.addCookie(c);
        session.setAttribute("email", email);
        response.sendRedirect("my_organisation_dashboard.jsp");
        return;
    }

    UserService userService = new UserService();
    RegisterUser user = userService.authenticate(email, password);

    if (user != null) {
        Cookie c = new Cookie("email", email);
        response.addCookie(c);
        session.setAttribute("email", email);
        session.setAttribute("userId", user.getId());
        response.sendRedirect("explore_events.jsp");
    } else {
        response.sendRedirect("sign_in.jsp?error=Invalid%20email%20or%20password");
    }
%>
</body></html>
