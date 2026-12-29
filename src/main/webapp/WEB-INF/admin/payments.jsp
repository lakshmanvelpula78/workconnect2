<%@ page contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ page import="java.util.List" %>
<%@ page import="com.workconnect.model.AdminPayment" %>

<%
    response.setHeader("Cache-Control", "no-store");

    // Additional administrator authorization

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
    // Prevent HTML injection

    private String escapeHtml(String value) {

        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }

    // Validate payment status

    private String safeStatus(String status) {

        if (status == null) return "UNKNOWN";

        switch (status) {

            case "SUCCESS":
            case "PENDING":
            case "FAILED":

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

    <title>Manage Demo Payments | WorkConnect</title>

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

    <h1>Manage Demo Payments</h1>

    <p>Monitor all simulated payment transactions.</p>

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
            This payment module does not process
            real financial transactions.
        </p>

    </div>

    <!-- Payment statistics -->

    <div class="summary-grid">

        <div class="summary-card">

            <h3>Total Demo Transactions</h3>

            <h2>${totalTransactions}</h2>

        </div>

        <div class="summary-card">

            <h3>Successful Simulations</h3>

            <h2>${successfulPayments}</h2>

        </div>

        <div class="summary-card">

            <h3>Total Demo Payment Volume</h3>

            <h2 class="green">

                ₹${totalAmount}

            </h2>

        </div>

    </div>

    <!-- Payment safety notice -->

    <div class="notice">

        All transactions are simulated.

        No real money has been transferred.

        Do not enter real bank details, card numbers,
        UPI PINs or OTPs.

    </div>

    <!-- Privacy notice -->

    <p>

        <strong>Privacy Notice:</strong>

        Transaction information is intended for
        authorized administrators only.

    </p>

    <div class="table-container">

        <table>

            <thead>

                <tr>

                    <th>Payment ID</th>
                    <th>Booking ID</th>
                    <th>Customer</th>
                    <th>Worker</th>
                    <th>Demo Amount</th>
                    <th>Simulated Method</th>
                    <th>Demo Transaction ID</th>
                    <th>Date</th>
                    <th>Demo Status</th>

                </tr>

            </thead>

            <tbody>

            <%

                List<?> payments =
                    (List<?>) request.getAttribute("payments");

                if (payments != null && !payments.isEmpty()) {

                    for (Object obj : payments) {

                        AdminPayment payment =
                            (AdminPayment) obj;

                        String status =
                            safeStatus(payment.paymentStatus());

            %>

                <tr>

                    <td>#<%= payment.id() %></td>

                    <td>#<%= payment.bookingId() %></td>

                    <td>

                        <%= escapeHtml(
                            payment.customerName()) %>

                    </td>

                    <td>

                        <%= escapeHtml(
                            payment.workerName()) %>

                    </td>

                    <td>

                        ₹<%= payment.amount().toPlainString() %>

                    </td>

                    <td>

                        <%= escapeHtml(
                            payment.paymentMethod()) %>

                    </td>

                    <td>

                        <%= escapeHtml(
                            payment.transactionId()) %>

                    </td>

                    <td>

                        <%= payment.paidAt() == null
                            ? "-" : payment.paidAt() %>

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

                        No demo payments found.

                    </td>

                </tr>

            <% } %>

            </tbody>

        </table>

    </div>

</div>

</body>

</html>