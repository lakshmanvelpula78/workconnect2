package com.workconnect.controller;


import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.workconnect.dao.WorkerAccountDAO;

@WebServlet("/worker/login")
public class WorkerLoginServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // Verify form security token

        HttpSession oldSession = request.getSession(false);

        String token = request.getParameter("loginToken");

        if (oldSession == null || token == null ||
            !token.equals(oldSession.getAttribute("loginToken"))) {

            response.sendError(403);
            return;
        }

        // Step 1: Receive form data

        String email = request.getParameter("email");

        String password = request.getParameter("password");

        if (email == null || password == null ||
            email.isBlank() || password.isEmpty() ||
            email.length() > 150 || password.length() > 128) {

            showError(request, response,
                    "Please enter valid credentials.");
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        // Step 2: Verify credentials

        WorkerAccountDAO dao = new WorkerAccountDAO();

        try {

            int workerId = dao.login(email, password);

            if (workerId != -1) {

                // Step 3: Create a fresh session

                oldSession.invalidate();

                HttpSession session = request.getSession();

                session.setAttribute("workerId", workerId);

                session.setAttribute("role", "WORKER");

                session.setAttribute("logoutToken",
                        UUID.randomUUID().toString());

                // Session timeout: 30 minutes

                session.setMaxInactiveInterval(30 * 60);

                // Step 4: Redirect to dashboard

                response.sendRedirect(
                    request.getContextPath()
                    + "/worker/dashboard");

            } else {

                showError(request, response,
                        "Invalid email or password.");
            }

        } catch (SQLException e) {

            log("Worker login failed", e);

            showError(request, response,
                    "Login failed. Please try again.");
        }
    }

    private void showError(
            HttpServletRequest request,
            HttpServletResponse response,
            String message)
            throws ServletException, IOException {

        request.setAttribute("error", message);

        request.getRequestDispatcher("/worker/login.jsp")
               .forward(request, response);
    }
}

