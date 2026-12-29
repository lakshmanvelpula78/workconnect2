package com.workconnect.controller;


import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.UserDAO;

@WebServlet("/user/login")
public class UserLoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.sendRedirect(
            request.getContextPath() + "/user/login.jsp");
    }
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession oldSession = request.getSession(false);

        String token = request.getParameter("userToken");

        if (oldSession == null || token == null ||
            !token.equals(oldSession.getAttribute("userToken"))) {

            response.sendError(403);
            return;
        }

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        if (email == null || email.isBlank() ||
            email.length() > 150 ||
            password == null || password.isEmpty() ||
            password.length() > 128) {

            response.sendError(400);
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        UserDAO dao = new UserDAO();

        try {

            int userId = dao.login(email, password);

            if (userId != -1) {

                oldSession.invalidate();

                HttpSession session = request.getSession();

                session.setAttribute("userId", userId);

                session.setAttribute("role", "USER");

                session.setAttribute("userToken",
                        UUID.randomUUID().toString());

                session.setMaxInactiveInterval(30 * 60);

                response.sendRedirect(
                    request.getContextPath()
                    + "/user/dashboard");

            } else {

                request.setAttribute("error",
                        "Invalid email or password.");

                request.getRequestDispatcher("/user/login.jsp")
                       .forward(request, response);
            }

        } catch (SQLException e) {

            log("User login failed", e);

            response.sendError(500,
                    "Unable to login. Please try again.");
        }
    }
}