<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%
    response.setHeader("Cache-Control", "no-store");
%>

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Worker Registration | WorkConnect Demo</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/auth.css">

</head>

<body>

<div class="auth-container">

    <div class="logo">WorkConnect</div>

    <div class="profile-icon">👷</div>

    <h2>Worker Registration</h2>

    <p>Create a demonstration worker account</p>

    <div style="background:#fff3cd;
                color:#664d03;
                padding:12px;
                border-radius:6px;
                margin-bottom:15px;
                font-size:13px;">

        WorkConnect is an educational student project.
        Please use test information and a unique password.
        No real employment or payments are provided.

    </div>

    <% if (request.getAttribute("error") != null) { %>

        <div class="error">
            Registration unsuccessful.
            Please check your details and try again.
        </div>

    <% } %>

    <% if ("1".equals(request.getParameter("registered"))) { %>

        <div class="success">
            Registration successful!
            You can now proceed to login.
        </div>

    <% } %>

    <form action="${pageContext.request.contextPath}/worker/register"
          method="post">

        <label for="email">Email Address</label>

        <input type="email"
               id="email"
               name="email"
               placeholder="Enter test email"
               maxlength="150"
               required>

        <label for="password">Password</label>

        <input type="password"
               id="password"
               name="password"
               placeholder="Enter unique test password"
               minlength="8"
               maxlength="128"
               autocomplete="new-password"
               required>

        <label for="confirmPassword">Confirm Password</label>

        <input type="password"
               id="confirmPassword"
               name="confirmPassword"
               placeholder="Confirm password"
               minlength="8"
               maxlength="128"
               autocomplete="new-password"
               required>

        <p style="font-size:12px; margin:12px 0;">

            Account information is stored in the WorkConnect
            database for educational testing purposes.
            Do not submit sensitive personal information.

        </p>

        <button type="submit">
            Register
        </button>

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