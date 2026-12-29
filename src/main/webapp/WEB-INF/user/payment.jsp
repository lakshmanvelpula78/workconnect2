<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="com.workconnect.model.Payment" %>

<%
    response.setHeader("Cache-Control", "no-store");

    // Verify customer authorization

    if (!"USER".equals(session.getAttribute("role")) ||
        !(session.getAttribute("userId")
            instanceof Integer userId) ||
        userId <= 0) {

        response.sendRedirect(
            request.getContextPath()
            + "/user/login.jsp");

        return;
    }

    // Validate payment information

    Object paymentData =
        request.getAttribute("payment");

    if (!(paymentData instanceof Payment payment) ||
        payment.bookingId() <= 0 ||
        payment.amount() == null ||
        payment.amount().signum() <= 0) {

        response.sendError(400,
            "Invalid demo payment information.");

        return;
    }

    // Validate payment token

    Object token =
        session.getAttribute("paymentToken");

    if (!(token instanceof String paymentToken) ||
        paymentToken.isEmpty()) {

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

    <title>Demo Payment | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/payment.css">

</head>

<body>

<header>

    <h2>WorkConnect Demo</h2>

    <a href="${pageContext.request.contextPath}/user/bookings">

        My Bookings

    </a>

</header>

<div class="payment-container">

    <h1>Simulated Payment</h1>

    <div class="demo-message">

        <strong>Educational Project Demo</strong>

        <p>
            This is a simulated payment system
            developed for educational purposes.
        </p>

        <p>
            No real money will be transferred.
            No bank or payment gateway is connected.
        </p>

        <p>
            Do not enter or share real card numbers,
            bank details, UPI PINs or OTPs.
        </p>

    </div>

    <div class="details">

        <p>

            <strong>Booking ID:</strong>

            #<%= payment.bookingId() %>

        </p>

        <p>

            <strong>Worker:</strong>

            <%= escapeHtml(payment.workerName()) %>

        </p>

        <p>

            <strong>Service:</strong>

            <%= escapeHtml(payment.category()) %>

        </p>

    </div>

    <div class="total">

        <p>Simulated Payment Amount</p>

        <h1>
            ₹<%= payment.amount().toPlainString() %>
        </h1>

    </div>

    <form action="${pageContext.request.contextPath}/user/payment"
          method="post">

        <input type="hidden"
               name="bookingId"
               value="<%= payment.bookingId() %>">

        <input type="hidden"
               name="paymentToken"
               value="<%= escapeHtml(paymentToken) %>">

        <h3>Select a Demo Payment Method</h3>

        <p>
            These options are for simulation only.
        </p>

        <label class="method">

            <input type="radio"
                   name="paymentMethod"
                   value="UPI"
                   required
                   checked>

            UPI (Demo)

        </label>

        <label class="method">

            <input type="radio"
                   name="paymentMethod"
                   value="CARD">

            Debit / Credit Card (Demo)

        </label>

        <label class="method">

            <input type="radio"
                   name="paymentMethod"
                   value="NET_BANKING">

            Net Banking (Demo)

        </label>

        <button type="submit">

            Simulate Payment

            ₹<%= payment.amount().toPlainString() %>

        </button>

    </form>

    <p style="font-size:13px;
              text-align:center;
              margin-top:15px;
              color:#555;">

        This action creates a demonstration transaction
        record in the WorkConnect database.

        It does not charge your bank account.

    </p>

    <a class="back-link"
       href="${pageContext.request.contextPath}/user/bookings">

        Back to My Bookings

    </a>

</div>

</body>

</html>