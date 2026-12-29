
<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="java.util.List"%>
<%@ page import="com.workconnect.model.CustomerBooking"%>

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

    <title>My Bookings | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/user-bookings.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

    <a href="${pageContext.request.contextPath}/user/dashboard">
        Back to Dashboard
    </a>

</header>

<div class="container">

    <h1>My Bookings</h1>

    <p>Track and manage your worker bookings.</p>

    <!-- Cancellation success message -->

    <% if ("1".equals(request.getParameter("cancelled"))) { %>

        <div class="success">
            Booking cancelled successfully!
        </div>

    <% } %>

    <!-- Review success message -->

    <% if ("1".equals(request.getParameter("reviewed"))) { %>

        <div class="success">
            Review submitted successfully!
        </div>

    <% } %>

    <!-- Payment success message -->

    <% if ("1".equals(request.getParameter("paid"))) { %>

        <div class="success">
            Demo payment completed successfully!
        </div>

    <% } %>

    <div class="booking-grid">

    <%

        List<?> bookings =
            (List<?>) request.getAttribute("bookings");

        if (bookings != null && !bookings.isEmpty()) {

            for (Object obj : bookings) {

                CustomerBooking booking =
                    (CustomerBooking) obj;

    %>

        <div class="booking-card">

            <div class="card-header">

                <h3>Booking #<%= booking.id() %></h3>

                <span class="status <%= escapeHtml(booking.status()) %>">

                    <%= escapeHtml(booking.status()) %>

                </span>

            </div>

            <h2>
                <%= escapeHtml(booking.workerName()) %>
            </h2>

            <p class="profession">

                <%= escapeHtml(booking.category()) %>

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

            <!-- PENDING STATUS -->

            <% if ("PENDING".equals(booking.status())) { %>

                <p class="pending-message">

                    Waiting for worker confirmation.

                </p>

                <form action="${pageContext.request.contextPath}/user/bookings"
                      method="post"
                      onsubmit="return confirm('Cancel this booking?');">

                    <input type="hidden"
                           name="bookingId"
                           value="<%= booking.id() %>">

                    <input type="hidden"
                           name="cancelToken"
                           value="${sessionScope.cancelToken}">

                    <button type="submit" class="cancel-btn">

                        Cancel Booking

                    </button>

                </form>

            <!-- ACCEPTED STATUS -->

            <% } else if ("ACCEPTED".equals(booking.status())) { %>

                <p class="accepted-message">

                    ✓ Worker accepted your booking.

                </p>

            <!-- REJECTED STATUS -->

            <% } else if ("REJECTED".equals(booking.status())) { %>

                <p class="rejected-message">

                    Worker rejected your booking.

                </p>

            <!-- CANCELLED STATUS -->

            <% } else if ("CANCELLED".equals(booking.status())) { %>

                <p>Booking has been cancelled.</p>

            <!-- IN PROGRESS STATUS -->

            <% } else if ("IN_PROGRESS".equals(booking.status())) { %>

                <p>Work is currently in progress.</p>

            <!-- COMPLETED STATUS -->

            <% } else if ("COMPLETED".equals(booking.status())) { %>

                <p class="accepted-message">

                    ✓ Work completed successfully.

                </p>

                <!-- Payment functionality -->

                <% if (!booking.paid()) { %>

                    <a class="pay-btn"
                       href="${pageContext.request.contextPath}/user/payment?bookingId=<%= booking.id() %>">

                        Pay Now (Demo) ₹<%= booking.totalAmount().toPlainString() %>

                    </a>

                <% } else { %>

                    <p class="accepted-message">

                        ✓ Demo Payment Successful

                    </p>

                <% } %>

                <!-- Rating and review functionality -->

                <% if (!booking.reviewed()) { %>

                    <a class="review-btn"
                       href="${pageContext.request.contextPath}/user/review?bookingId=<%= booking.id() %>">

                        ★ Rate Worker

                    </a>

                <% } else { %>

                    <p class="accepted-message">

                        ✓ Review submitted

                    </p>

                <% } %>

            <% } %>

        </div>

    <%

            }

        } else {

    %>

        <div class="empty">

            <h2>No Bookings Found</h2>

            <p>You have not booked any workers yet.</p>

            <a class="browse-btn"
               href="${pageContext.request.contextPath}/workers">

                Find Workers

            </a>

        </div>

    <% } %>

    </div>

</div>

</body>

</html>
