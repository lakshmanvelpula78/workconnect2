
package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.BookingDAO;

@WebServlet("/worker/dashboard")
public class WorkerDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BookingDAO dao = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("workerId") == null ||
            !"WORKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath()
                + "/worker/login.jsp");

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int accountId =
            (Integer) session.getAttribute("workerId");

        try {

            request.setAttribute(
                "pendingBookings",
                dao.countPendingBookings(accountId));

            request.setAttribute(
                "completedJobs",
                dao.countCompletedJobs(accountId));

            request.setAttribute(
                "totalEarnings",
                dao.getTotalEarnings(accountId));
            request.setAttribute(
            	    "paidEarnings",
            	    dao.getPaidEarnings(accountId));
            request.getRequestDispatcher(
                    "/WEB-INF/worker/dashboard.jsp")
                   .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}
