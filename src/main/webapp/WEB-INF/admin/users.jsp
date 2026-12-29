<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="com.workconnect.model.AdminUser" %>

<%
    response.setHeader("Cache-Control", "no-store");

    // Additional admin authorization check

    if (!"ADMIN".equals(session.getAttribute("role")) ||
        !(session.getAttribute("adminId")
            instanceof Integer adminId) ||
        adminId <= 0) {

        response.sendRedirect(
            request.getContextPath()
            + "/admin/login.jsp");

        return;
    }
%>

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

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Manage Users | WorkConnect Demo</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/admin-management.css">

</head>

<body>

<header>

    <h2>WorkConnect Admin</h2>

    <a href="${pageContext.request.contextPath}/admin/dashboard">

        Back to Dashboard

    </a>

</header>

<div class="container">

    <h1>Manage Users</h1>

    <p>View all registered customers.</p>

    <!-- Educational project notice -->

    <div style="background:#fff3cd;
                color:#664d03;
                padding:15px;
                border-radius:8px;
                margin:15px 0;">

        <strong>Educational Project Demo</strong>

        <p>
            WorkConnect is a student project intended
            for demonstration and testing purposes.
            Please use fictional customer information.
        </p>

    </div>

    <!-- Privacy notice -->

    <p>

        <strong>Privacy Notice:</strong>

        Customer information is intended for authorized
        administrators only. Do not share or misuse
        customer details.

    </p>

    <div class="table-container">

        <table>

            <thead>

                <tr>

                    <th>User ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Location</th>

                </tr>

            </thead>

            <tbody>

            <%

                List<?> users =
                    (List<?>) request.getAttribute("users");

                if (users != null && !users.isEmpty()) {

                    for (Object obj : users) {

                        AdminUser user = (AdminUser) obj;

            %>

                <tr>

                    <td>#<%= user.id() %></td>

                    <td>
                        <%= escapeHtml(user.name()) %>
                    </td>

                    <td>
                        <%= escapeHtml(user.email()) %>
                    </td>

                    <td>
                        <%= escapeHtml(user.phone()) %>
                    </td>

                    <td>
                        <%= escapeHtml(user.location()) %>
                    </td>

                </tr>

            <%

                    }

                } else {

            %>

                <tr>

                    <td colspan="5">

                        No users found.

                    </td>

                </tr>

            <% } %>

            </tbody>

        </table>

    </div>

</div>

</body>

</html>