
<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%
    response.setHeader("Cache-Control", "no-store");

    // Verify administrator authorization
    Object adminIdObj = session.getAttribute("adminId");

    if (!"ADMIN".equals(session.getAttribute("role")) ||
        !(adminIdObj instanceof Integer) ||
        ((Integer) adminIdObj) <= 0) {

        response.sendRedirect(
            request.getContextPath() + "/admin/login.jsp");

        return;
    }

    // Validate admin token
    Object token = session.getAttribute("adminToken");

    if (!(token instanceof String) ||
        ((String) token).isEmpty()) {

        response.sendError(403);
        return;
    }

    String adminToken = (String) token;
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

    <title>Admin Dashboard | WorkConnect Demo</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/dashboard.css">

</head>

<body>

<header>

    <div class="logo">
        WorkConnect Admin
    </div>

    <form action="${pageContext.request.contextPath}/admin/logout"
          method="post">

        <input type="hidden"
               name="adminToken"
               value="<%= escapeHtml(adminToken) %>">

        <button class="logout" type="submit">
            Logout
        </button>

    </form>

</header>

<div class="sidebar">

    <h3>Admin Panel</h3>

    <a href="${pageContext.request.contextPath}/admin/dashboard">
        Dashboard
    </a>

    <a href="${pageContext.request.contextPath}/admin/workers">
        Manage Workers
    </a>

    <a href="${pageContext.request.contextPath}/admin/workers">
        Worker Approvals
    </a>

    <a href="${pageContext.request.contextPath}/admin/users">
        👥 Manage Users
    </a>

    <a href="${pageContext.request.contextPath}/admin/bookings">
        📋 Manage Bookings
    </a>

    <a href="${pageContext.request.contextPath}/admin/payments">
        💳 Manage Demo Payments
    </a>

</div>

<main>

    <section class="welcome">

        <h1>Welcome, Administrator!</h1>

        <p>Manage the WorkConnect educational platform.</p>

    </section>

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

            Worker approvals, bookings and payments
            are for demonstration only.

            No real financial transactions are processed.
        </p>

    </div>

    <!-- Dashboard statistics -->

    <div class="cards">

        <div class="card">

            <h3>Total Users</h3>

            <h1>${totalUsers}</h1>

        </div>

        <div class="card">

            <h3>Total Workers</h3>

            <h1>${totalWorkers}</h1>

        </div>

        <div class="card">

            <h3>Pending Approvals</h3>

            <h1>${pendingWorkers}</h1>

        </div>

        <div class="card">

            <h3>Approved Workers</h3>

            <h1>${approvedWorkers}</h1>

        </div>

    </div>

    <!-- Worker management -->

    <section class="profile-section">

        <h2>Worker Management</h2>

        <p>
            Review worker profiles and approve or reject
            them before displaying approved workers
            to customers.
        </p>

        <a href="${pageContext.request.contextPath}/admin/workers">
            Manage Worker Approvals
        </a>

    </section>

    <!-- Administrator responsibilities -->

    <section class="profile-section">

        <h2>Administrator Responsibilities</h2>

        <p>Review registered customer accounts.</p>

        <p>Manage worker profiles and approvals.</p>

        <p>Monitor customer and worker bookings.</p>

        <p>Monitor simulated payment transactions.</p>

        <p>Protect customer and worker information.</p>

    </section>

    <!-- Privacy notice -->

    <section class="profile-section">

        <h2>Privacy and Security</h2>

        <p>
            This dashboard is restricted to authorized
            administrators.
        </p>

        <p>
            Do not share customer information,
            passwords or confidential account details.
        </p>

        <p>
            Always log out after completing your work.
        </p>

    </section>

</main>

</body>

</html>
