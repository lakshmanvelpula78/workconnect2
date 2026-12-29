
package com.workconnect.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.WorkerDAO;
import com.workconnect.model.WorkerListing;

@WebServlet("/workers")
public class WorkersServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("userId") == null ||
            !"USER".equals(session.getAttribute("role"))) {

            response.sendRedirect(
                request.getContextPath()
                + "/user/login.jsp");

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        String category = request.getParameter("category");

        String location = request.getParameter("location");

        String price = request.getParameter("maxRate");

        if (category == null) category = "";

        if (location == null) location = "";

        if (price == null) price = "";

        category = category.trim();

        location = location.trim();

        price = price.trim();

        BigDecimal maxRate = null;

        if (location.length() > 100 ||
            category.length() > 50) {

            response.sendError(400, "Invalid search input");

            return;
        }

        if (!price.isEmpty()) {

            try {

                if (!price.matches("\\d{1,8}(\\.\\d{1,2})?")) {

                    throw new NumberFormatException();
                }

                maxRate = new BigDecimal(price);

            } catch (NumberFormatException e) {

                response.sendError(400, "Invalid hourly rate");

                return;
            }
        }

        WorkerDAO dao = new WorkerDAO();

        try {

            List<WorkerListing> workers =
                dao.searchWorkers(category, location, maxRate);

            request.setAttribute("workers", workers);

            request.setAttribute("category", category);

            request.setAttribute("location", location);

            request.setAttribute("maxRate", price);

            request.getRequestDispatcher(
                    "/WEB-INF/user/workers.jsp")
                   .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to search workers", e);
        }
    }
}
