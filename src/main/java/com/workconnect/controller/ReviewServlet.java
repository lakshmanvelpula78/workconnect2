
package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.ReviewDAO;

@WebServlet("/user/review")
public class ReviewServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final ReviewDAO dao = new ReviewDAO();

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

        try {

            int bookingId = Integer.parseInt(
                request.getParameter("bookingId"));

            String workerName =
                dao.findReviewableWorker(bookingId, userId);

            if (workerName == null) {

                response.sendError(409,
                    "Booking cannot be reviewed or already reviewed");

                return;
            }

            if (session.getAttribute("reviewToken") == null) {

                session.setAttribute(
                    "reviewToken",
                    UUID.randomUUID().toString());
            }

            request.setAttribute("bookingId", bookingId);

            request.setAttribute("workerName", workerName);

            request.getRequestDispatcher(
                "/WEB-INF/user/review.jsp")
                .forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(400, "Invalid booking ID");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }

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
                request.getContextPath()
                + "/user/login.jsp");

            return;
        }

        String token = request.getParameter("reviewToken");

        if (token == null ||
            !token.equals(
                session.getAttribute("reviewToken"))) {

            response.sendError(403, "Invalid request");

            return;
        }

        int userId =
            (Integer) session.getAttribute("userId");

        try {

            int bookingId = Integer.parseInt(
                request.getParameter("bookingId"));

            int rating = Integer.parseInt(
                request.getParameter("rating"));

            String comment = request.getParameter("comment");

            if (bookingId <= 0 ||
                rating < 1 || rating > 5 ||
                comment == null ||
                comment.isBlank() ||
                comment.length() > 1000) {

                response.sendError(400, "Invalid review");

                return;
            }

            boolean saved = dao.addReview(
                bookingId,
                userId,
                rating,
                comment.trim());

            if (saved) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/user/bookings?reviewed=1");

            } else {

                response.sendError(409,
                    "Review already submitted or booking not eligible");
            }

        } catch (IllegalArgumentException e) {

            response.sendError(400, "Invalid review details");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}
