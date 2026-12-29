
package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.math.BigDecimal;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.BookingDAO;

@WebServlet("/worker/earnings")
public class WorkerEarningsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BookingDAO dao = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !"WORKER".equals(session.getAttribute("role"))
                || session.getAttribute("workerId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/worker/login.jsp");

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int accountId =
            (Integer) session.getAttribute("workerId");

        try {

            BigDecimal totalEarnings =
                dao.getTotalEarnings(accountId);

            BigDecimal paidEarnings =
                dao.getPaidEarnings(accountId);

            BigDecimal pendingEarnings =
                totalEarnings.subtract(paidEarnings);

            request.setAttribute(
                "totalEarnings", totalEarnings);

            request.setAttribute(
                "paidEarnings", paidEarnings);

            request.setAttribute(
                "pendingEarnings", pendingEarnings);

            request.setAttribute(
                "payments", dao.getWorkerPayments(accountId));

            request.getRequestDispatcher(
                "/WEB-INF/worker/earnings.jsp")
                .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}
