package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.AdminDAO;
import com.workconnect.model.WorkerReview;

@WebServlet("/admin/workers")
public class AdminWorkersServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // 1. Verify administrator session

    private boolean isAdmin(HttpSession session) {

        return session != null &&
               "ADMIN".equals(session.getAttribute("role")) &&
               session.getAttribute("adminId")
                   instanceof Integer adminId &&
               adminId > 0;
    }

    // 2. Display all workers

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        if (!isAdmin(session)) {

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/login.jsp");

            return;
        }

        AdminDAO dao = new AdminDAO();

        try {

            List<WorkerReview> workers =
                    dao.getAllWorkers();

            request.setAttribute("workers", workers);

            request.getRequestDispatcher(
                    "/WEB-INF/admin/workers.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            log("Unable to retrieve workers", e);

            response.sendError(500,
                    "Unable to retrieve workers.");
        }
    }

    // 3. Approve or reject worker

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        response.setHeader("Cache-Control", "no-store");

        HttpSession session = request.getSession(false);

        // Verify admin authorization

        if (!isAdmin(session)) {

            response.sendError(403,
                    "Access denied.");

            return;
        }

        // Verify CSRF security token

        String token = request.getParameter("adminToken");

        if (token == null ||
            !token.equals(session.getAttribute("adminToken"))) {

            response.sendError(403,
                    "Invalid security token.");

            return;
        }

        // Validate requested action

        String action = request.getParameter("action");

        String status;

        if ("approve".equals(action)) {

            status = "APPROVED";

        } else if ("reject".equals(action)) {

            status = "REJECTED";

        } else {

            response.sendError(400,
                    "Invalid action.");

            return;
        }

        try {

            // Validate worker ID

            int workerId = Integer.parseInt(
                    request.getParameter("workerId"));

            if (workerId <= 0) {

                response.sendError(400,
                        "Invalid worker ID.");

                return;
            }

            AdminDAO dao = new AdminDAO();

            // Update worker approval status

            boolean updated =
                    dao.updateWorkerStatus(workerId, status);

            if (!updated) {

                response.sendError(404,
                        "Worker not found.");

                return;
            }

            // Record administrator activity

            log("Admin ID: "
                    + session.getAttribute("adminId")
                    + " | Worker ID: " + workerId
                    + " | Status: " + status);

            // Redirect after successful update

            response.sendRedirect(
                    request.getContextPath()
                    + "/admin/workers?updated=1");

        } catch (IllegalArgumentException e) {

            response.sendError(400,
                    "Invalid worker details.");

        } catch (SQLException e) {

            log("Unable to update worker status", e);

            response.sendError(500,
                    "Unable to update worker status.");
        }
    }
}