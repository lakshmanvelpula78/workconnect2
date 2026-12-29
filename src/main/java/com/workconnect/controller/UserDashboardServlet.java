package com.workconnect.controller;



import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/user/dashboard")
public class UserDashboardServlet extends HttpServlet {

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

        request.getRequestDispatcher(
                "/WEB-INF/user/dashboard.jsp")
               .forward(request, response);
    }
}
