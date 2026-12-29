
package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.time.*;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.BookingDAO;
import com.workconnect.model.WorkerListing;

@WebServlet("/user/book")
public class BookingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final BookingDAO dao = new BookingDAO();

    // Display booking form

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("userId") == null ||
            !"USER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath() + "/user/login.jsp");

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        try {

            int workerId = Integer.parseInt(
                    request.getParameter("workerId"));

            WorkerListing worker = dao.findWorker(workerId);

            if (worker == null) {

                response.sendError(404,
                        "Worker is not available");

                return;
            }

            if (session.getAttribute("bookingToken") == null) {

                session.setAttribute("bookingToken",
                        UUID.randomUUID().toString());
            }

            request.setAttribute("worker", worker);

            request.getRequestDispatcher(
                    "/WEB-INF/user/booking.jsp")
                   .forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(400, "Invalid worker ID");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }

    // Submit booking

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("userId") == null ||
            !"USER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath() + "/user/login.jsp");

            return;
        }

        String token = request.getParameter("bookingToken");

        if (token == null ||
            !token.equals(session.getAttribute("bookingToken"))) {

            response.sendError(403, "Invalid request");

            return;
        }

        try {

            int userId =
                (Integer) session.getAttribute("userId");

            int workerId = Integer.parseInt(
                    request.getParameter("workerId"));

            LocalDate date = LocalDate.parse(
                    request.getParameter("bookingDate"));

            LocalTime time = LocalTime.parse(
                    request.getParameter("bookingTime"));

            int hours = Integer.parseInt(
                    request.getParameter("hours"));

            String address = request.getParameter("address");

            String description =
                    request.getParameter("description");

            LocalDateTime bookingDateTime =
                    LocalDateTime.of(date, time);

            LocalDateTime now = LocalDateTime.now(
                    ZoneId.of("Asia/Kolkata"));

            if (!bookingDateTime.isAfter(now) ||
                hours < 1 || hours > 12 ||
                address == null || address.isBlank() ||
                address.length() > 500 ||
                description == null ||
                description.isBlank() ||
                description.length() > 1000) {

                response.sendError(400,
                        "Invalid booking details");

                return;
            }

            int bookingId;

            synchronized (session) {

                if (!token.equals(
                        session.getAttribute("bookingToken"))) {

                    response.sendError(403,
                            "Booking request already submitted");

                    return;
                }

                bookingId = dao.createBooking(
                        userId,
                        workerId,
                        date,
                        time,
                        hours,
                        address.trim(),
                        description.trim());

                if (bookingId == -1) {

                    response.sendError(409,
                            "Worker is no longer available");

                    return;
                }

                session.removeAttribute("bookingToken");

                session.setAttribute("lastBookingId", bookingId);
            }

            response.sendRedirect(
                request.getContextPath()
                + "/user/booking-success");

        } catch (IllegalArgumentException |
                 DateTimeException |
                 NullPointerException e) {

            response.sendError(400, "Invalid booking input");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}
