
<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="java.util.List"%>
<%@ page import="com.workconnect.model.BookingRequest"%>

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
<html>

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Booking Requests | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/worker-bookings.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

    <a href="${pageContext.request.contextPath}/worker/dashboard">
        Back to Dashboard
    </a>

</header>

<div class="container">

    <h1>Booking Requests</h1>

    <p>View and manage your customer bookings.</p>

    <% if ("1".equals(request.getParameter("updated"))) { %>

        <div class="success">
            Booking status updated successfully!
        </div>

    <% } %>

    <div class="booking-grid">

    <%
        List<?> bookings =
            (List<?>) request.getAttribute("bookings");

        if (bookings != null && !bookings.isEmpty()) {

            for (Object obj : bookings) {

                BookingRequest booking =
                    (BookingRequest) obj;
    %>

        <div class="booking-card">

            <div class="card-header">

                <h2>Booking #<%= booking.id() %></h2>

                <span class="status <%= escapeHtml(booking.status()) %>">

                    <%= escapeHtml(booking.status()) %>

                </span>

            </div>

            <p>
                <strong>Customer:</strong>
                <%= escapeHtml(booking.customerName()) %>
            </p>

            <p>
                <strong>Date:</strong>
                <%= booking.bookingDate() %>
            </p>

            <p>
                <strong>Time:</strong>
                <%= booking.bookingTime() %>
            </p>

            <p>
                <strong>Working Hours:</strong>
                <%= booking.hours() %>
            </p>

            <p>
                <strong>Address:</strong>
                <%= escapeHtml(booking.address()) %>
            </p>

            <p>
                <strong>Description:</strong>
                <%= escapeHtml(booking.description()) %>
            </p>

            <div class="amount">

                ₹<%= booking.totalAmount().toPlainString() %>

            </div>


<% if ("PENDING".equals(booking.status())) { %>

    <form action="${pageContext.request.contextPath}/worker/bookings"
          method="post"
          class="actions">

        <input type="hidden"
               name="bookingId"
               value="<%= booking.id() %>">

        <input type="hidden"
               name="workerBookingToken"
               value="${sessionScope.workerBookingToken}">

        <button type="submit"
                name="action"
                value="accept"
                class="accept-btn">

            Accept

        </button>

        <button type="submit"
                name="action"
                value="reject"
                class="reject-btn">

            Reject

        </button>

    </form>

<% } else if ("ACCEPTED".equals(booking.status())) { %>

    <form action="${pageContext.request.contextPath}/worker/bookings"
          method="post"
          class="actions">

        <input type="hidden"
               name="bookingId"
               value="<%= booking.id() %>">

        <input type="hidden"
               name="workerBookingToken"
               value="${sessionScope.workerBookingToken}">

        <button type="submit"
                name="action"
                value="start"
                class="start-btn">

            Start Work

        </button>

    </form>

<% } else if ("IN_PROGRESS".equals(booking.status())) { %>

    <form action="${pageContext.request.contextPath}/worker/bookings"
          method="post"
          class="actions"
          onsubmit="return confirm('Is the work completed?');">

        <input type="hidden"
               name="bookingId"
               value="<%= booking.id() %>">

        <input type="hidden"
               name="workerBookingToken"
               value="${sessionScope.workerBookingToken}">

        <button type="submit"
                name="action"
                value="complete"
                class="complete-btn">

            Complete Work

        </button>

    </form>

<% } else if ("COMPLETED".equals(booking.status())) { %>

    <p class="completed-message">

        ✓ Job completed successfully!

    </p>

<% } %>


        </div>

    <%
            }

        } else {
    %>

        <div class="empty">

            <h2>No Booking Requests</h2>

            <p>New customer bookings will appear here.</p>

        </div>

    <% } %>

    </div>

</div>

</body>
</html>
