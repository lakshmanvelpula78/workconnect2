
<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%@ page import="java.util.List"%>
<%@ page import="com.workconnect.model.WorkerPayment"%>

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

    <title>My Earnings | WorkConnect</title>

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

    <h1>My Earnings</h1>

    <p>Track your job earnings and demo payment history.</p>

    <div class="summary-grid">

        <div class="summary-card">

            <h3>Total Estimated Earnings</h3>

            <h2>₹${totalEarnings}</h2>

        </div>

        <div class="summary-card">

            <h3>Demo Payments Received</h3>

            <h2 class="green">₹${paidEarnings}</h2>

        </div>

        <div class="summary-card">

            <h3>Pending Demo Payments</h3>

            <h2 class="orange">₹${pendingEarnings}</h2>

        </div>

    </div>

    <div class="notice">

        These are simulated payments.
        No real money has been transferred.

    </div>

    <h2>Payment History</h2>

    <div class="table-container">

        <table>

            <thead>

                <tr>
                    <th>Booking ID</th>
                    <th>Customer</th>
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

                        WorkerPayment payment =
                            (WorkerPayment) obj;

            %>

                <tr>

                    <td>#<%= payment.bookingId() %></td>

                    <td>
                        <%= escapeHtml(payment.customerName()) %>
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

                    <td colspan="7">

                        No payments received yet.

                    </td>

                </tr>

            <% } %>

            </tbody>

        </table>

    </div>

</div>

</body>
</html>
