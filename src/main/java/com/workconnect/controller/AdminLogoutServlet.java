
package com.workconnect.controller;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/admin/logout")
public class AdminLogoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);

        if (session != null) {

            String token = request.getParameter("adminToken");

            if (!"ADMIN".equals(session.getAttribute("role")) ||
                token == null ||
                !token.equals(session.getAttribute("adminToken"))) {

                response.sendError(403);
                return;
            }

            session.invalidate();
        }

        response.sendRedirect(
            request.getContextPath()
            + "/admin/login.jsp");
    }
}
