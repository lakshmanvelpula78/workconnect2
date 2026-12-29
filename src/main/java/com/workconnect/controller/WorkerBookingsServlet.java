
package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.BookingDAO;
import com.workconnect.model.BookingRequest;

@WebServlet("/worker/bookings")
public class WorkerBookingsServlet extends HttpServlet {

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

        if (session.getAttribute("workerBookingToken") == null) {

            session.setAttribute(
                "workerBookingToken",
                UUID.randomUUID().toString());
        }

        try {

            List<BookingRequest> bookings =
                dao.getWorkerBookings(accountId);

            request.setAttribute("bookings", bookings);

            request.getRequestDispatcher(
                    "/WEB-INF/worker/bookings.jsp")
                   .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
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

        String token =
            request.getParameter("workerBookingToken");

        if (token == null ||
            !token.equals(
                session.getAttribute("workerBookingToken"))) {

            response.sendError(403, "Invalid request");

            return;
        }

        int accountId =
            (Integer) session.getAttribute("workerId");

        String action = request.getParameter("action");

        String status;

        if ("accept".equals(action)) {

            status = "ACCEPTED";

        } else if ("reject".equals(action)) {

            status = "REJECTED";

        } else if ("start".equals(action)) {

            status = "IN_PROGRESS";

        } else if ("complete".equals(action)) {

            status = "COMPLETED";

        } else {

            response.sendError(400, "Invalid action");

            return;
        }

        try {

            int bookingId = Integer.parseInt(
                request.getParameter("bookingId"));

            if (bookingId <= 0) {

                response.sendError(400, "Invalid booking ID");

                return;
            }

            boolean updated = dao.updateBookingStatus(
                    bookingId, accountId, status);

            if (updated) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/worker/bookings?updated=1");

            } else {

                response.sendError(409,
                    "Booking unavailable or already processed");
            }

        } catch (NumberFormatException e) {

            response.sendError(400, "Invalid booking ID");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}
