package com.workconnect.controller;



import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/worker/logout")
public class WorkerLogoutServlet extends HttpServlet {

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {

            String token = request.getParameter("logoutToken");

            if (token == null ||
                !token.equals(session.getAttribute("logoutToken"))) {

                response.sendError(403);
                return;
            }

            session.invalidate();
        }

        response.sendRedirect(
            request.getContextPath()
            + "/worker/login.jsp");
    }
}

