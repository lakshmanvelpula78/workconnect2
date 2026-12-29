<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%
    response.setHeader("Cache-Control", "no-store");

    if (session.getAttribute("adminToken") == null) {
        session.setAttribute("adminToken",
            java.util.UUID.randomUUID().toString());
    }
%>

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Admin Login | WorkConnect Demo</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/auth.css">

</head>

<body>

<div class="auth-container">

    <div class="logo">WorkConnect</div>

    <div class="profile-icon">🛡️</div>

    <h2>Admin Login</h2>

    <p>Authorized administrators only</p>

    <div style="background:#fff3cd;
                color:#664d03;
                padding:12px;
                border-radius:6px;
                margin-bottom:15px;
                font-size:13px;">

        WorkConnect is an educational student project.
        This administration portal is restricted to
        authorized project administrators.

    </div>

    <% if (request.getAttribute("error") != null) { %>

        <div class="error">
            Login unsuccessful.
            Please check your credentials.
        </div>

    <% } %>

    <form action="${pageContext.request.contextPath}/admin/login"
          method="post">

        <input type="hidden"
               name="adminToken"
               value="${sessionScope.adminToken}">

        <label for="email">Admin Email Address</label>

        <input type="email"
               id="email"
               name="email"
               maxlength="150"
               autocomplete="username"
               placeholder="Enter admin email"
               required>

        <label for="password">Password</label>

        <input type="password"
               id="password"
               name="password"
               maxlength="128"
               autocomplete="current-password"
               placeholder="Enter password"
               required>

        <button type="submit">
            Login as Admin
        </button>

    </form>

    <a href="../index.jsp" class="home-link">
        Back to Home
    </a>

</div>

</body>
</html>