package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.AdminDAO;

@WebServlet("/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        // Step 1: Prevent browser caching

        response.setHeader("Cache-Control", "no-store");

        // Step 2: Retrieve existing session

        HttpSession session = request.getSession(false);

        // Step 3: Verify admin authentication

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

        // Step 4: Create DAO object

        AdminDAO dao = new AdminDAO();

        try {

            // Step 5: Retrieve dashboard statistics

            request.setAttribute("totalUsers",
                    dao.countUsers());

            request.setAttribute("totalWorkers",
                    dao.countWorkers());

            request.setAttribute("pendingWorkers",
                    dao.countPendingWorkers());

            request.setAttribute("approvedWorkers",
                    dao.countApprovedWorkers());

            // Step 6: Forward to protected JSP

            request.getRequestDispatcher(
                    "/WEB-INF/admin/dashboard.jsp")
                   .forward(request, response);

        } catch (SQLException e) {

            // Step 7: Handle database errors

            log("Unable to load admin dashboard", e);

            response.sendError(500,
                    "Unable to load dashboard. Try again later.");
        }
    }
}