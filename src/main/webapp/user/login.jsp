<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%
    response.setHeader("Cache-Control", "no-store");

    if (session.getAttribute("userToken") == null) {
        session.setAttribute("userToken",
            java.util.UUID.randomUUID().toString());
    }
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Customer Login | WorkConnect Demo</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/auth.css">
</head>

<body>

<div class="auth-container">

    <div class="logo">WorkConnect</div>

    <h2>Customer Login</h2>

    <p>Educational Worker Booking Platform</p>

    <div style="background:#fff3cd;
                color:#664d03;
                padding:10px;
                border-radius:6px;
                margin-bottom:15px;
                font-size:13px;">

        This is a student demonstration project.
        Please use test credentials only.
        No real payments are processed.

    </div>

    <% if ("1".equals(request.getParameter("registered"))) { %>

        <div class="success">
            Registration successful! Please login.
        </div>

    <% } %>

    <% if (request.getAttribute("error") != null) { %>

        <div class="error">
            Login unsuccessful. Please check your credentials.
        </div>

    <% } %>

    <form action="${pageContext.request.contextPath}/user/login"
          method="post">

        <input type="hidden" name="userToken"
               value="${sessionScope.userToken}">

        <label for="email">Email Address</label>

        <input type="email"
               id="email"
               name="email"
               maxlength="150"
               autocomplete="username"
               placeholder="Enter test email"
               required>

        <label for="password">Password</label>

        <input type="password"
               id="password"
               name="password"
               maxlength="128"
               autocomplete="current-password"
               placeholder="Enter password"
               required>

        <button type="submit">Login</button>

    </form>

    <div class="bottom-text">

        Don't have an account?

        <a href="register.jsp">Register</a>

    </div>

    <a href="../index.jsp" class="home-link">
        Back to Home
    </a>

</div>

</body>
</html>