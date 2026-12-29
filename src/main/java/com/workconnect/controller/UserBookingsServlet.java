
package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.BookingDAO;
import com.workconnect.model.CustomerBooking;

@WebServlet("/user/bookings")
public class UserBookingsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BookingDAO dao = new BookingDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("userId") == null ||
            !"USER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath()
                + "/user/login.jsp");

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int userId =
            (Integer) session.getAttribute("userId");

        if (session.getAttribute("cancelToken") == null) {

            session.setAttribute(
                "cancelToken",
                UUID.randomUUID().toString());
        }

        try {

            List<CustomerBooking> bookings =
                dao.getUserBookings(userId);

            request.setAttribute("bookings", bookings);

            request.getRequestDispatcher(
                    "/WEB-INF/user/bookings.jsp")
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
            session.getAttribute("userId") == null ||
            !"USER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath()
                + "/user/login.jsp");

            return;
        }

        String token = request.getParameter("cancelToken");

        if (token == null ||
            !token.equals(
                session.getAttribute("cancelToken"))) {

            response.sendError(403, "Invalid request");

            return;
        }

        int userId =
            (Integer) session.getAttribute("userId");

        try {

            int bookingId = Integer.parseInt(
                request.getParameter("bookingId"));

            if (bookingId <= 0) {

                response.sendError(400, "Invalid booking ID");

                return;
            }

            boolean cancelled =
                dao.cancelBooking(bookingId, userId);

            if (cancelled) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/user/bookings?cancelled=1");

            } else {

                response.sendError(409,
                    "Booking cannot be cancelled");
            }

        } catch (NumberFormatException e) {

            response.sendError(400, "Invalid booking ID");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}
