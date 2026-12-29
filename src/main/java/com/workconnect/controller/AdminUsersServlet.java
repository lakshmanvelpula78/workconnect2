package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.AdminDAO;

@WebServlet("/admin/users")
public class AdminUsersServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final AdminDAO dao = new AdminDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1: Prevent browser caching

        response.setHeader("Cache-Control", "no-store");

        // Step 2: Retrieve existing session

        HttpSession session = request.getSession(false);

        // Step 3: Verify administrator authorization

        if (session == null ||
            !"ADMIN".equals(session.getAttribute("role")) ||
            !(session.getAttribute("adminId")
                instanceof Integer adminId) ||
            adminId <= 0) {

            response.sendRedirect(
                request.getContextPath()
                + "/admin/login.jsp");

            return;
        }

        try {

            // Step 4: Retrieve registered customers

            request.setAttribute(
                    "users", dao.getAllUsers());

            // Step 5: Forward to protected JSP

            request.getRequestDispatcher(
                    "/WEB-INF/admin/users.jsp")
                   .forward(request, response);

        } catch (SQLException e) {

            // Step 6: Handle database errors securely

            log("Unable to retrieve customer details", e);

            response.sendError(500,
                    "Unable to load customer details.");
        }
    }
}