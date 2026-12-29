
package com.workconnect.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import com.workconnect.dao.UserDAO;
import com.workconnect.model.UserProfile;

@WebServlet("/user/profile")
public class UserProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null
                || !"USER".equals(session.getAttribute("role"))
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/user/login.jsp");

            return;
        }

        response.setHeader("Cache-Control", "no-store");

        int userId = (Integer) session.getAttribute("userId");

        try {

            UserProfile profile = dao.getUserProfile(userId);

            if (profile == null) {

                response.sendError(404, "Profile not found");

                return;
            }

            if (session.getAttribute("userProfileToken") == null) {

                session.setAttribute(
                    "userProfileToken",
                    UUID.randomUUID().toString());
            }

            request.setAttribute("profile", profile);

            request.getRequestDispatcher(
                "/WEB-INF/user/profile.jsp")
                .forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null
                || !"USER".equals(session.getAttribute("role"))
                || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/user/login.jsp");

            return;
        }

        String token = request.getParameter("userProfileToken");

        if (token == null ||
                !token.equals(session.getAttribute("userProfileToken"))) {

            response.sendError(403, "Invalid request");

            return;
        }

        int userId = (Integer) session.getAttribute("userId");

        String name = request.getParameter("name");
        String phone = request.getParameter("phone");
        String location = request.getParameter("location");

        if (name == null || phone == null || location == null) {

            response.sendError(400, "Missing profile details");

            return;
        }

        name = name.trim();
        phone = phone.trim();
        location = location.trim();

        if (name.isBlank() || name.length() > 100
                || !phone.matches("[0-9]{10}")
                || location.isBlank()
                || location.length() > 100) {

            response.sendError(400, "Invalid profile details");

            return;
        }

        try {

            boolean updated = dao.updateUserProfile(
                userId, name, phone, location);

            if (updated || dao.getUserProfile(userId) != null) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/user/profile?updated=1");

            } else {

                response.sendError(404, "Profile not found");
            }

        } catch (SQLException e) {

            throw new ServletException(e);
        }
    }
}
