<%@ page language="java"
    contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="com.workconnect.model.WorkerReview" %>

<%
    response.setHeader("Cache-Control", "no-store");

    if (!"ADMIN".equals(session.getAttribute("role")) ||
        !(session.getAttribute("adminId")
            instanceof Integer adminId) ||
        adminId <= 0) {

        response.sendRedirect(
            request.getContextPath()
            + "/admin/login.jsp");

        return;
    }

    String adminToken =
        (String) session.getAttribute("adminToken");

    if (adminToken == null || adminToken.isEmpty()) {

        response.sendError(403);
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

    <title>Manage Workers | WorkConnect Demo</title>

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

    <h1>Manage Workers</h1>

    <p>View, approve and reject registered worker profiles.</p>

    <div style="background:#fff3cd;
                color:#664d03;
                padding:15px;
                border-radius:8px;
                margin:15px 0;">

        <strong>Educational Project Demo</strong>

        <p>
            WorkConnect is a student project.
            Worker approvals are for demonstration only
            and do not represent professional certification.
        </p>

    </div>

    <p>
        <strong>Privacy Notice:</strong>
        Worker information is intended for authorized
        administrators only.
    </p>

    <% if ("1".equals(request.getParameter("updated"))) { %>

        <p style="color:green;">

            Worker status updated successfully.

        </p>

    <% } %>

    <div class="table-container">

        <table>

            <thead>

                <tr>

                    <th>ID</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>Phone</th>
                    <th>Category</th>
                    <th>Location</th>
                    <th>Experience</th>
                    <th>Hourly Rate</th>
                    <th>Availability</th>
                    <th>Status</th>
                    <th>Action</th>

                </tr>

            </thead>

            <tbody>

            <%

                List<?> workers =
                    (List<?>) request.getAttribute("workers");

                if (workers != null && !workers.isEmpty()) {

                    for (Object obj : workers) {

                        WorkerReview worker =
                            (WorkerReview) obj;

            %>

                <tr>

                    <td>#<%= worker.id() %></td>

                    <td>
                        <%= escapeHtml(worker.name()) %>
                    </td>

                    <td>
                        <%= escapeHtml(worker.email()) %>
                    </td>

                    <td>
                        <%= escapeHtml(worker.phone()) %>
                    </td>

                    <td>
                        <%= escapeHtml(worker.category()) %>
                    </td>

                    <td>
                        <%= escapeHtml(worker.location()) %>
                    </td>

                    <td>
                        <%= worker.experience() %> years
                    </td>

                    <td>
                        ₹<%= worker.hourlyRate().toPlainString() %>
                    </td>

                    <td>

                        <%= worker.available()
                            ? "Available"
                            : "Unavailable" %>

                    </td>

                    <td>

                        <% if ("APPROVED".equals(
                                worker.approvalStatus())) { %>

                            <span style="color:green;">
                                APPROVED
                            </span>

                        <% } else if ("REJECTED".equals(
                                worker.approvalStatus())) { %>

                            <span style="color:red;">
                                REJECTED
                            </span>

                        <% } else { %>

                            <span style="color:#996600;">
                                <%= escapeHtml(
                                    worker.approvalStatus()) %>
                            </span>

                        <% } %>

                    </td>

                    <td>

                        <form method="post"
                              action="${pageContext.request.contextPath}/admin/workers">

                            <input type="hidden"
                                   name="adminToken"
                                   value="<%= escapeHtml(adminToken) %>">

                            <input type="hidden"
                                   name="workerId"
                                   value="<%= worker.id() %>">

                            <% if (!"APPROVED".equals(
                                    worker.approvalStatus())) { %>

                                <button type="submit"
                                        name="action"
                                        value="approve"
                                        style="background:green;
                                               color:white;
                                               padding:8px;
                                               border:0;
                                               border-radius:5px;">

                                    Approve

                                </button>

                            <% } %>

                            <% if (!"REJECTED".equals(
                                    worker.approvalStatus())) { %>

                                <button type="submit"
                                        name="action"
                                        value="reject"
                                        style="background:#dc2626;
                                               color:white;
                                               padding:8px;
                                               border:0;
                                               border-radius:5px;">

                                    Reject

                                </button>

                            <% } %>

                        </form>

                    </td>

                </tr>

            <%

                    }

                } else {

            %>

                <tr>

                    <td colspan="11">

                        No workers found.

                    </td>

                </tr>

            <% } %>

            </tbody>

        </table>

    </div>

</div>

</body>

</html>