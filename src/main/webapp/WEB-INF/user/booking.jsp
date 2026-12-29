
<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="com.workconnect.model.WorkerListing"%>
<%@ page import="java.time.LocalDate"%>
<%@ page import="java.time.ZoneId"%>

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
    WorkerListing worker =
        (WorkerListing) request.getAttribute("worker");

    if (worker == null) {

        response.sendRedirect(
            request.getContextPath() + "/workers");

        return;
    }
%>

<!DOCTYPE html>
<html>

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Book Worker | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/booking.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

</header>

<div class="booking-container">

    <h1>Book Your Worker</h1>

    <div class="worker-details">

        <h2><%= escapeHtml(worker.name()) %></h2>

        <p><%= escapeHtml(worker.category()) %></p>

        <p>Location: <%= escapeHtml(worker.location()) %></p>

        <h3>₹<%= worker.hourlyRate().toPlainString() %>/hour</h3>

    </div>

    <form action="${pageContext.request.contextPath}/user/book"
          method="post">

        <input type="hidden"
               name="workerId"
               value="<%= worker.id() %>">

        <input type="hidden"
               name="bookingToken"
               value="${sessionScope.bookingToken}">

        <label>Booking Date</label>

        <input type="date"
               name="bookingDate"
               min="<%= LocalDate.now(ZoneId.of("Asia/Kolkata")) %>"
               required>

        <label>Booking Time</label>

        <input type="time"
               name="bookingTime"
               required>

        <label>Working Hours</label>

        <input type="number"
               name="hours"
               id="hours"
               min="1"
               max="12"
               value="1"
               oninput="calculateTotal()"
               required>

        <label>Work Address</label>

        <textarea name="address"
                  maxlength="500"
                  placeholder="Enter complete address"
                  required></textarea>

        <label>Work Description</label>

        <textarea name="description"
                  maxlength="1000"
                  placeholder="Describe the required work"
                  required></textarea>

        <div class="total">

            Estimated Total:

            ₹<span id="total">
                <%= worker.hourlyRate().toPlainString() %>
            </span>

        </div>

        <button type="submit">

            Confirm Booking

        </button>

        <a class="back-link"
           href="${pageContext.request.contextPath}/workers">

            Back to Workers

        </a>

    </form>

</div>

<script>

    const rate = <%= worker.hourlyRate().toPlainString() %>;

    function calculateTotal() {

        let hours = Number(
            document.getElementById("hours").value
        );

        let total = rate * hours;

        document.getElementById("total").textContent =
            total.toFixed(2);
    }

</script>

</body>
</html>
