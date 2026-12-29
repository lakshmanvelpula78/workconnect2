
package com.workconnect.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Set;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.workconnect.dao.WorkerAccountDAO;
import com.workconnect.model.WorkerProfile;

@WebServlet("/worker/profile")
public class WorkerProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final Set<String> CATEGORIES = Set.of(
        "Electrician", "Plumber", "Carpenter",
        "Painter", "Construction", "Cleaning"
    );

    // 1. Display profile page

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("workerId") == null ||
            !"WORKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(request.getContextPath()
                    + "/worker/login.jsp");

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int accountId =
            (Integer) session.getAttribute("workerId");

        if (session.getAttribute("profileToken") == null) {

            session.setAttribute("profileToken",
                UUID.randomUUID().toString());
        }

        WorkerAccountDAO dao = new WorkerAccountDAO();

        try {

            WorkerProfile profile =
                dao.findProfessionalProfile(accountId);

            request.setAttribute("profile", profile);

            request.getRequestDispatcher(
                    "/WEB-INF/worker/profile.jsp")
                    .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to retrieve profile", e);
        }
    }

    // 2. Save professional details

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("workerId") == null ||
            !"WORKER".equals(session.getAttribute("role"))) {

            response.sendRedirect(request.getContextPath()
                    + "/worker/login.jsp");

            return;
        }

        String token = request.getParameter("profileToken");

        if (token == null ||
            !token.equals(session.getAttribute("profileToken"))) {

            response.sendError(403);
            return;
        }

        int accountId =
            (Integer) session.getAttribute("workerId");

        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String category = request.getParameter("category");
        String location = request.getParameter("location");

        boolean available = "true".equals(
                request.getParameter("available"));

        // Validate text fields

        if (name == null || name.isBlank() ||
            name.trim().length() > 100 ||
            phone == null ||
            !phone.matches("[0-9]{10}") ||
            category == null ||
            !CATEGORIES.contains(category) ||
            location == null || location.isBlank() ||
            location.trim().length() > 100) {

            request.setAttribute("error",
                    "Please enter valid professional details.");

            doGet(request, response);
            return;
        }

        try {

            int experience = Integer.parseInt(
                    request.getParameter("experience"));

            String rate = request.getParameter("hourlyRate");

            if (rate == null ||
                !rate.matches("[0-9]{1,8}(\\.[0-9]{1,2})?")) {

                throw new NumberFormatException();
            }

            BigDecimal hourlyRate = new BigDecimal(rate);

            if (experience < 0 || experience > 80 ||
                hourlyRate.signum() <= 0) {

                throw new NumberFormatException();
            }

            WorkerProfile profile = new WorkerProfile(
            	    name.trim(),
            	    phone,
            	    category,
            	    location.trim(),
            	    experience,
            	    hourlyRate,
            	    available,
            	    false,
            	    "PENDING"
            	);
            WorkerAccountDAO dao = new WorkerAccountDAO();

            dao.saveProfessionalProfile(accountId, profile);

            response.sendRedirect(request.getContextPath()
                    + "/worker/profile?saved=1");

        } catch (NumberFormatException e) {

            request.setAttribute("error",
                    "Enter valid experience and charges.");

            doGet(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to save worker profile", e);
        }
    }
}
