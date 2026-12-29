<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="com.workconnect.model.AdminBooking" %>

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
    // Prevent HTML and JavaScript injection

    private String escapeHtml(String value) {

        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    // Allow only valid booking status values

    private String safeStatus(String status) {

        if (status == null) return "UNKNOWN";

        switch (status) {

            case "PENDING":
            case "ACCEPTED":
            case "REJECTED":
            case "IN_PROGRESS":
            case "COMPLETED":
            case "CANCELLED":

                return status;

            default:

                return "UNKNOWN";
        }
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Manage Bookings | WorkConnect Demo</title>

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

    <h1>Manage Bookings</h1>

    <p>Monitor all customer and worker bookings.</p>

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
            Bookings and payment amounts are simulated.
            No real payments are processed.
        </p>

    </div>

    <!-- Privacy notice -->

    <p>

        <strong>Privacy Notice:</strong>

        Booking information is intended for authorized
        administrators only.

    </p>

    <div class="table-container">

        <table>

            <thead>

                <tr>

                    <th>Booking ID</th>
                    <th>Customer</th>
                    <th>Worker</th>
                    <th>Service</th>
                    <th>Date</th>
                    <th>Time</th>
                    <th>Hours</th>
                    <th>Demo Amount</th>
                    <th>Status</th>

                </tr>

            </thead>

            <tbody>

            <%

                List<?> bookings =
                    (List<?>) request.getAttribute("bookings");

                if (bookings != null && !bookings.isEmpty()) {

                    for (Object obj : bookings) {

                        AdminBooking booking =
                            (AdminBooking) obj;

                        String status =
                            safeStatus(booking.status());

            %>

                <tr>

                    <td>#<%= booking.id() %></td>

                    <td>
                        <%= escapeHtml(booking.customerName()) %>
                    </td>

                    <td>
                        <%= escapeHtml(booking.workerName()) %>
                    </td>

                    <td>
                        <%= escapeHtml(booking.category()) %>
                    </td>

                    <td>
                        <%= booking.bookingDate() %>
                    </td>

                    <td>
                        <%= booking.bookingTime() %>
                    </td>

                    <td>
                        <%= booking.hours() %>
                    </td>

                    <td>
                        ₹<%= booking.totalAmount().toPlainString() %>
                    </td>

                    <td>

                        <span class="status <%= status %>">

                            <%= status %>

                        </span>

                    </td>

                </tr>

            <%

                    }

                } else {

            %>

                <tr>

                    <td colspan="9">

                        No bookings found.

                    </td>

                </tr>

            <% } %>

            </tbody>

        </table>

    </div>

</div>

</body>

</html>