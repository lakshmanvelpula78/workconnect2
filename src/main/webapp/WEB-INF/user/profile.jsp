
<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="com.workconnect.model.UserProfile"%>

<%!
    private String escapeHtml(String value) {

        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<%
    UserProfile profile =
        (UserProfile) request.getAttribute("profile");
%>

<!DOCTYPE html>
<html>
<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>My Profile | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/user-profile.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

    <a href="${pageContext.request.contextPath}/user/dashboard">
        Back to Dashboard
    </a>

</header>

<div class="profile-container">

    <div class="profile-card">

        <div class="avatar">👤</div>

        <h1>My Profile</h1>

        <p>View and update your personal details.</p>

        <% if ("1".equals(request.getParameter("updated"))) { %>

            <div class="success">
                Profile updated successfully!
            </div>

        <% } %>

        <form action="${pageContext.request.contextPath}/user/profile"
              method="post">

            <input type="hidden"
                   name="userProfileToken"
                   value="${sessionScope.userProfileToken}">

            <label>Full Name</label>

            <input type="text"
                   name="name"
                   value="<%= escapeHtml(profile.name()) %>"
                   maxlength="100"
                   required>

            <label>Email Address</label>

            <input type="email"
                   value="<%= escapeHtml(profile.email()) %>"
                   readonly>

            <label>Mobile Number</label>

            <input type="tel"
                   name="phone"
                   value="<%= escapeHtml(profile.phone()) %>"
                   pattern="[0-9]{10}"
                   maxlength="10"
                   required>

            <label>Location</label>

            <input type="text"
                   name="location"
                   value="<%= escapeHtml(profile.location()) %>"
                   maxlength="100"
                   required>

            <button type="submit">

                Update Profile

            </button>

        </form>

    </div>

</div>

</body>
</html>
