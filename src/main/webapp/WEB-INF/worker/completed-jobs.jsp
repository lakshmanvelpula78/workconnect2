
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

    <title>Completed Jobs | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/worker-history.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

    <a href="${pageContext.request.contextPath}/worker/dashboard">
        Back to Dashboard
    </a>

</header>

<div class="container">

    <h1>Completed Jobs</h1>

    <p>View your successfully completed work.</p>

    <div class="job-grid">

    <%

        List<?> jobs =
            (List<?>) request.getAttribute("jobs");

        if (jobs != null && !jobs.isEmpty()) {

            for (Object obj : jobs) {

                BookingRequest job = (BookingRequest) obj;

    %>

        <div class="job-card">

            <div class="card-header">

                <h3>Booking #<%= job.id() %></h3>

                <span class="status">COMPLETED</span>

            </div>

            <p>
                <strong>Customer:</strong>
                <%= escapeHtml(job.customerName()) %>
            </p>

            <p>
                <strong>Date:</strong>
                <%= job.bookingDate() %>
            </p>

            <p>
                <strong>Time:</strong>
                <%= job.bookingTime() %>
            </p>

            <p>
                <strong>Working Hours:</strong>
                <%= job.hours() %>
            </p>

            <p>
                <strong>Address:</strong>
                <%= escapeHtml(job.address()) %>
            </p>

            <p>
                <strong>Description:</strong>
                <%= escapeHtml(job.description()) %>
            </p>

            <div class="amount">

                ₹<%= job.totalAmount().toPlainString() %>

            </div>

            <p class="success">
                ✓ Work completed successfully
            </p>

        </div>

    <%

            }

        } else {

    %>

        <div class="job-card">

            <h2>No Completed Jobs</h2>

            <p>Your completed jobs will appear here.</p>

        </div>

    <% } %>

    </div>

</div>

</body>
</html>
