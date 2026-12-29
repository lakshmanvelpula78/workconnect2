package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.AdminDAO;

@WebServlet("/admin/login")
public class AdminLoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final int MAX_ATTEMPTS = 5;

    private static final long LOCK_TIME = 5 * 60 * 1000L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        response.setHeader("Cache-Control", "no-store");

        HttpSession oldSession = request.getSession(false);

        String token = request.getParameter("adminToken");

        // Step 1: Verify security token

        if (oldSession == null || token == null ||
            !token.equals(oldSession.getAttribute("adminToken"))) {

            response.sendError(403);
            return;
        }

        // Step 2: Check temporary login restriction

        Long lockUntil =
            (Long) oldSession.getAttribute("adminLockUntil");

        if (lockUntil != null) {

            if (System.currentTimeMillis() < lockUntil) {

                response.setHeader("Retry-After", "300");

                response.sendError(429,
                    "Too many login attempts. Try again later.");

                return;
            }

            oldSession.removeAttribute("adminLockUntil");
            oldSession.removeAttribute("adminLoginAttempts");
        }

        // Step 3: Read login details

        String email = request.getParameter("email");
        String password = request.getParameter("password");

        // Step 4: Validate input

        if (email == null || email.isBlank() ||
            email.length() > 150 ||
            password == null || password.isEmpty() ||
            password.length() > 128) {

            response.sendError(400);
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        AdminDAO dao = new AdminDAO();

        try {

            // Step 5: Verify credentials

            int adminId = dao.login(email, password);

            if (adminId > 0) {

                // Prevent session fixation

                oldSession.invalidate();

                HttpSession session = request.getSession();

                session.setAttribute("adminId", adminId);

                session.setAttribute("role", "ADMIN");

                session.setAttribute("adminToken",
                        UUID.randomUUID().toString());

                session.setMaxInactiveInterval(30 * 60);

                response.sendRedirect(
                    request.getContextPath()
                    + "/admin/dashboard");

            } else {

                // Count unsuccessful login attempts

                Integer attempts = (Integer)
                    oldSession.getAttribute("adminLoginAttempts");

                if (attempts == null) {
                    attempts = 0;
                }

                attempts++;

                oldSession.setAttribute(
                    "adminLoginAttempts", attempts);

                if (attempts >= MAX_ATTEMPTS) {

                    oldSession.setAttribute(
                        "adminLockUntil",
                        System.currentTimeMillis() + LOCK_TIME);

                    response.setHeader("Retry-After", "300");

                    response.sendError(429,
                        "Too many login attempts. Try again later.");

                    return;
                }

                request.setAttribute("error",
                    "Invalid email or password.");

                request.getRequestDispatcher("/admin/login.jsp")
                       .forward(request, response);
            }

        } catch (SQLException e) {

            log("Admin login failed", e);

            response.sendError(500, "Unable to login.");
        }
    }
}