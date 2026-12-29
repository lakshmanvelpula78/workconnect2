
<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="java.util.List"%>
<%@ page import="com.workconnect.model.UserPayment"%>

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

    <title>Payment History | WorkConnect</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/worker-history.css">

</head>

<body>

<header>

    <h2>WorkConnect</h2>

    <a href="${pageContext.request.contextPath}/user/dashboard">

        Back to Dashboard

    </a>

</header>

<div class="container">

    <h1>Payment History</h1>

    <p>View your successful demo transactions.</p>

    <div class="summary-grid">

        <div class="summary-card">

            <h3>Total Demo Amount Spent</h3>

            <h2 class="green">₹${totalSpent}</h2>

        </div>

        <div class="summary-card">

            <h3>Successful Transactions</h3>

            <h2>${paymentCount}</h2>

        </div>

    </div>

    <div class="notice">

        These are simulated transactions.
        No real money has been deducted.

    </div>

    <h2>Transaction History</h2>

    <div class="table-container">

        <table>

            <thead>

                <tr>

                    <th>Booking ID</th>
                    <th>Worker</th>
                    <th>Service</th>
                    <th>Amount</th>
                    <th>Method</th>
                    <th>Transaction ID</th>
                    <th>Date</th>
                    <th>Status</th>

                </tr>

            </thead>

            <tbody>

            <%

                List<?> payments =
                    (List<?>) request.getAttribute("payments");

                if (payments != null && !payments.isEmpty()) {

                    for (Object obj : payments) {

                        UserPayment payment =
                            (UserPayment) obj;

            %>

                <tr>

                    <td>#<%= payment.bookingId() %></td>

                    <td>
                        <%= escapeHtml(payment.workerName()) %>
                    </td>

                    <td>
                        <%= escapeHtml(payment.category()) %>
                    </td>

                    <td>
                        ₹<%= payment.amount().toPlainString() %>
                    </td>

                    <td>
                        <%= escapeHtml(payment.paymentMethod()) %>
                    </td>

                    <td>
                        <%= escapeHtml(payment.transactionId()) %>
                    </td>

                    <td>
                        <%= payment.paidAt() %>
                    </td>

                    <td>
                        <span class="status">SUCCESS</span>
                    </td>

                </tr>

            <%

                    }

                } else {

            %>

                <tr>

                    <td colspan="8">

                        No payment transactions found.

                    </td>

                </tr>

            <% } %>

            </tbody>

        </table>

    </div>

</div>

</body>
</html>
