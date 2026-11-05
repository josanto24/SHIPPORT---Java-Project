package com.shipportmanagement.service;

import com.shipportmanagement.model.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.util.Map;

/** Shares the authenticated-user session format between JSON and Servlet endpoints. */
@Service
public class AuthenticationSessionService {

    public void establishSession(HttpSession session, User user) {
        session.setAttribute("fullName", user.getDisplayName());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("role", user.getRole().name());
    }

    /** Replaces any pre-authentication session before attaching the authenticated identity. */
    public void establishSession(HttpServletRequest request, User user) {
        HttpSession previous = request.getSession(false);
        if (previous != null) {
            previous.invalidate();
        }
        establishSession(request.getSession(true), user);
    }

    public Map<String, String> getSessionUser(HttpSession session) {
        String fullName = (String) session.getAttribute("fullName");
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");

        if (fullName == null || role == null) {
            return null;
        }
        return Map.of(
                "fullName", fullName,
                "username", username != null ? username : fullName,
                "role", role
        );
    }

    public boolean hasValidRole(HttpSession session) {
        String role = (String) session.getAttribute("role");
        return "ADMIN".equals(role) || "USER".equals(role);
    }

    public void invalidateSession(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }

    public void clearSessionCookie(HttpServletRequest request, HttpServletResponse response) {
        String contextPath = request.getContextPath();
        response.addHeader("Set-Cookie", "JSESSIONID=; Path="
                + (contextPath == null || contextPath.isEmpty() ? "/" : contextPath + "/")
                + "; Max-Age=0; HttpOnly; SameSite=Lax" + (request.isSecure() ? "; Secure" : ""));
    }
}
