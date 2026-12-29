package com.workconnect.controller;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/user/logout")
public class UserLogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {

            String token = request.getParameter("userToken");

            if (!"USER".equals(session.getAttribute("role")) ||
                token == null ||
                !token.equals(session.getAttribute("userToken"))) {

                response.sendError(403);
                return;
            }

            session.invalidate();
        }

        response.sendRedirect(
            request.getContextPath()
            + "/user/login.jsp");
    }
}