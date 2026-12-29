
package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.math.BigDecimal;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.PaymentDAO;
import com.workconnect.model.UserPayment;

@WebServlet("/user/payments")
public class UserPaymentsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PaymentDAO dao = new PaymentDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !"USER".equals(session.getAttribute("role"))
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/user/login.jsp");

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int userId = (Integer) session.getAttribute("userId");

        try {

            List<UserPayment> payments =
                dao.getUserPayments(userId);

            BigDecimal totalSpent = BigDecimal.ZERO;

            for (UserPayment payment : payments) {

                totalSpent = totalSpent.add(payment.amount());
            }

            request.setAttribute("payments", payments);

            request.setAttribute("totalSpent", totalSpent);

            request.setAttribute("paymentCount", payments.size());

            request.getRequestDispatcher(
                "/WEB-INF/user/payments.jsp")
                .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}
