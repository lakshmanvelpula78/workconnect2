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

    <title>Customer Registration | WorkConnect Demo</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/auth.css">

</head>

<body>

<div class="auth-container">

    <div class="logo">WorkConnect</div>

    <h2>Customer Registration</h2>

    <p>Create a demonstration account</p>

    <div style="background:#fff3cd;
                color:#664d03;
                padding:12px;
                border-radius:6px;
                margin-bottom:15px;
                font-size:13px;">

        WorkConnect is an educational student project.
        Please use fictional personal information and a
        unique test password. No real payments are processed.

    </div>

    <% if (request.getAttribute("error") != null) { %>

        <div class="error">
            Registration unsuccessful.
            Please check your details and try again.
        </div>

    <% } %>

    <form action="${pageContext.request.contextPath}/user/register"
          method="post">

        <input type="hidden"
               name="userToken"
               value="${sessionScope.userToken}">

        <label for="name">Full Name</label>

        <input type="text"
               id="name"
               name="name"
               maxlength="100"
               placeholder="Enter test name"
               required>

        <label for="email">Email Address</label>

        <input type="email"
               id="email"
               name="email"
               maxlength="150"
               placeholder="Enter test email"
               required>

        <label for="phone">Mobile Number</label>

        <input type="tel"
               id="phone"
               name="phone"
               pattern="[0-9]{10}"
               maxlength="10"
               placeholder="Enter test mobile number"
               required>

        <label for="location">Location</label>

        <input type="text"
               id="location"
               name="location"
               maxlength="100"
               placeholder="Enter test location"
               required>

        <label for="password">Password</label>

        <input type="password"
               id="password"
               name="password"
               minlength="15"
               maxlength="128"
               autocomplete="new-password"
               placeholder="Minimum 15 characters"
               required>

        <label for="confirmPassword">Confirm Password</label>

        <input type="password"
               id="confirmPassword"
               name="confirmPassword"
               minlength="15"
               maxlength="128"
               autocomplete="new-password"
               placeholder="Confirm password"
               required>

        <p style="font-size:12px; margin:12px 0;">
            Submitted account information is stored in
            the WorkConnect database to demonstrate
            registration and booking functionality.
            Do not submit sensitive personal information.
        </p>

        <button type="submit">Register</button>

    </form>

    <div class="bottom-text">

        Already have an account?

        <a href="login.jsp">Login</a>

    </div>

    <a href="../index.jsp" class="home-link">
        Back to Home
    </a>

</div>

</body>
</html>