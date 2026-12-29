
package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.PaymentDAO;
import com.workconnect.model.Payment;

@WebServlet("/user/payment")
public class PaymentServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PaymentDAO dao = new PaymentDAO();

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

            Payment payment =
                dao.getPaymentDetails(bookingId, userId);

            if (payment == null) {

                response.sendError(409,
                    "Booking already paid or not eligible");

                return;
            }

            if (session.getAttribute("paymentToken") == null) {

                session.setAttribute(
                    "paymentToken",
                    UUID.randomUUID().toString());
            }

            request.setAttribute("payment", payment);

            request.getRequestDispatcher(
                "/WEB-INF/user/payment.jsp")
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

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("userId") == null ||
            !"USER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath()
                + "/user/login.jsp");

            return;
        }

        String token =
            request.getParameter("paymentToken");

        if (token == null ||
            !token.equals(
                session.getAttribute("paymentToken"))) {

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

            String method =
                request.getParameter("paymentMethod");

            boolean paid = dao.makePayment(
                bookingId, userId, method);

            if (paid) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/user/bookings?paid=1");

            } else {

                response.sendError(409,
                    "Payment already recorded or booking not eligible");
            }

        } catch (IllegalArgumentException e) {

            response.sendError(400, "Invalid payment details");

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}
