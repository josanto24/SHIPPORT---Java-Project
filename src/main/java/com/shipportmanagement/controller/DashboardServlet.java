package com.shipportmanagement.controller;

import com.shipportmanagement.service.AuthenticationSessionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

/** Serves the JSP dashboard only for an authenticated ADMIN or USER session. */
public class DashboardServlet extends HttpServlet {

    private final AuthenticationSessionService sessionService;

    public DashboardServlet(AuthenticationSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        var session = request.getSession(false);
        if (session == null || !sessionService.hasValidRole(session)) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }
        Map<String, String> user = sessionService.getSessionUser(session);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login.html");
            return;
        }
        String displayName = user.get("fullName");
        String role = user.get("role");
        request.setAttribute("dashboardDisplayName", escapeHtml(displayName));
        request.setAttribute("dashboardRoleLabel", "ADMIN".equals(role) ? "Administrator" : "User");
        request.setAttribute("dashboardInitials", escapeHtml(initials(displayName)));
        request.getRequestDispatcher("/WEB-INF/jsp/dashboard.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        response.sendError(HttpServletResponse.SC_METHOD_NOT_ALLOWED);
    }

    private String initials(String name) {
        String[] parts = name.trim().split("\\s+");
        StringBuilder result = new StringBuilder(2);
        for (String part : parts) {
            if (!part.isEmpty()) {
                result.appendCodePoint(part.codePointAt(0));
                if (result.codePointCount(0, result.length()) == 2) {
                    break;
                }
            }
        }
        return result.toString().toUpperCase(java.util.Locale.ROOT);
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
