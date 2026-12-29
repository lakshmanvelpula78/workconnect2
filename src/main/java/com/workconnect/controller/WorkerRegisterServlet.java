package com.workconnect.controller;



import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.workconnect.dao.WorkerAccountDAO;

@WebServlet("/worker/register")
public class WorkerRegisterServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Step 1: Receive form details

        String email = request.getParameter("email");

        String password = request.getParameter("password");

        String confirmPassword =
                request.getParameter("confirmPassword");

        // Step 2: Validate details

        if (email == null ||
            password == null ||
            confirmPassword == null) {

            showError(request, response,
                    "Please fill all fields.");

            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.length() > 150 ||
            !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            showError(request, response,
                    "Please enter a valid email.");

            return;
        }

        if (password.length() < 8 ||
            password.length() > 128) {

            showError(request, response,
                    "Password must contain 8 to 128 characters.");

            return;
        }

        if (!password.equals(confirmPassword)) {

            showError(request, response,
                    "Passwords do not match.");

            return;
        }

        // Step 3: Store details in MySQL

        WorkerAccountDAO dao = new WorkerAccountDAO();

        try {

            dao.register(email, password);

            // Step 4: Registration successful

            response.sendRedirect(
                request.getContextPath()
                + "/worker/register.jsp?registered=1");

        } catch (SQLException e) {

            if (e.getErrorCode() == 1062) {

                showError(request, response,
                        "Email already registered.");

            } else {

                log("Worker registration failed", e);

                showError(request, response,
                        "Registration failed. Please try again.");
            }
        }
    }

    private void showError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);

        request.getRequestDispatcher("/worker/register.jsp")
               .forward(request, response);
    }
}

