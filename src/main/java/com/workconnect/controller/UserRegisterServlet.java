package com.workconnect.controller;


import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.UserDAO;

@WebServlet("/user/register")
public class UserRegisterServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        String token = request.getParameter("userToken");

        if (session == null || token == null ||
            !token.equals(session.getAttribute("userToken"))) {

            response.sendError(403);
            return;
        }

        String name = request.getParameter("name");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String location = request.getParameter("location");
        String password = request.getParameter("password");

        String confirmPassword =
            request.getParameter("confirmPassword");

        // Validate user details

        if (name == null || name.isBlank() ||
            name.length() > 100 ||
            email == null || email.length() > 150 ||
            !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") ||
            phone == null || !phone.matches("[0-9]{10}") ||
            location == null || location.isBlank() ||
            location.length() > 100 ||
            password == null || password.length() < 15 ||
            password.length() > 128) {

            showError(request, response,
                    "Please enter valid registration details.");

            return;
        }

        if (!password.equals(confirmPassword)) {

            showError(request, response,
                    "Passwords do not match.");

            return;
        }

        UserDAO dao = new UserDAO();

        try {

            dao.register(
                name.trim(),
                email.trim().toLowerCase(Locale.ROOT),
                phone,
                password,
                location.trim()
            );

            response.sendRedirect(
                request.getContextPath()
                + "/user/login.jsp?registered=1");

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                showError(request, response,
                        "Email already registered.");

            } else {

                log("User registration failed", e);

                showError(request, response,
                        "Registration failed. Please try again.");
            }
        }
    }

    private void showError(HttpServletRequest request,
                           HttpServletResponse response,
                           String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);

        request.getRequestDispatcher("/user/register.jsp")
               .forward(request, response);
    }
}
