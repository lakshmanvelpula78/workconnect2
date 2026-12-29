<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%
    response.setHeader("Cache-Control", "no-store");

    if (session.getAttribute("loginToken") == null) {
        session.setAttribute("loginToken",
            java.util.UUID.randomUUID().toString());
    }
%>

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Worker Login | WorkConnect Demo</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/auth.css">

</head>

<body>

<div class="auth-container">

    <div class="logo">WorkConnect</div>

    <div class="profile-icon">👷</div>

    <h2>Worker Login</h2>

    <p>Login to your demonstration worker account.</p>

    <div style="background:#fff3cd;
                color:#664d03;
                padding:12px;
                border-radius:6px;
                margin-bottom:15px;
                font-size:13px;">

        WorkConnect is an educational student project.
        Please use test credentials only.
        No real employment or payments are provided.

    </div>

    <% if (request.getAttribute("error") != null) { %>

        <div class="error">
            Login unsuccessful.
            Please check your credentials.
        </div>

    <% } %>

    <form action="${pageContext.request.contextPath}/worker/login"
          method="post">

        <input type="hidden"
               name="loginToken"
               value="${sessionScope.loginToken}">

        <label for="email">Email Address</label>

        <input type="email"
               id="email"
               name="email"
               placeholder="Enter test email"
               maxlength="150"
               autocomplete="username"
               required>

        <label for="password">Password</label>

        <input type="password"
               id="password"
               name="password"
               placeholder="Enter your password"
               maxlength="128"
               autocomplete="current-password"
               required>

        <button type="submit">
            Login as Worker
        </button>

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