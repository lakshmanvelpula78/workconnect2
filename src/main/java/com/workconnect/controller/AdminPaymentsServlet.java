package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.AdminDAO;
import com.workconnect.model.AdminPayment;

@WebServlet("/admin/payments")
public class AdminPaymentsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AdminDAO dao = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1: Prevent browser caching

        response.setHeader("Cache-Control", "no-store");

        // Step 2: Retrieve existing session

        HttpSession session = request.getSession(false);

        // Step 3: Verify administrator authorization

        if (session == null ||
            !"ADMIN".equals(session.getAttribute("role")) ||
            !(session.getAttribute("adminId")
                instanceof Integer adminId) ||
            adminId <= 0) {

            response.sendRedirect(
                request.getContextPath()
                + "/admin/login.jsp");

            return;
        }

        try {

            // Step 4: Retrieve demo payment transactions

            List<AdminPayment> payments =
                    dao.getAllPayments();

            BigDecimal totalAmount = BigDecimal.ZERO;

            int successfulPayments = 0;

            // Step 5: Calculate payment statistics

            for (AdminPayment payment : payments) {

                if ("SUCCESS".equals(
                        payment.paymentStatus())) {

                    totalAmount =
                        totalAmount.add(payment.amount());

                    successfulPayments++;
                }
            }

            // Step 6: Set JSP attributes

            request.setAttribute(
                    "payments", payments);

            request.setAttribute(
                    "totalAmount", totalAmount);

            request.setAttribute(
                    "successfulPayments",
                    successfulPayments);

            request.setAttribute(
                    "totalTransactions",
                    payments.size());

            // Step 7: Forward to protected JSP

            request.getRequestDispatcher(
                    "/WEB-INF/admin/payments.jsp")
                   .forward(request, response);

        } catch (SQLException e) {

            // Step 8: Handle database errors securely

            log("Unable to retrieve demo payments", e);

            response.sendError(500,
                    "Unable to load payment details.");
        }
    }
}