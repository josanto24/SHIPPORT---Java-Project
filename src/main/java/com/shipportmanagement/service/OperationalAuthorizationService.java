package com.shipportmanagement.service;

import com.shipportmanagement.exception.OperationalApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class OperationalAuthorizationService {
    private final AuthenticationSessionService sessionService;

    public OperationalAuthorizationService(AuthenticationSessionService sessionService) {
        this.sessionService = sessionService;
    }

    public void requireReadAccess(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null || !sessionService.hasValidRole(session)) {
            throw new OperationalApiException(HttpStatus.UNAUTHORIZED, "Please sign in to access operational data.");
        }
    }

    public void requireAdmin(HttpServletRequest request) {
        requireReadAccess(request);
        HttpSession session = request.getSession(false);
        if (!"ADMIN".equals(session.getAttribute("role"))) {
            throw new OperationalApiException(HttpStatus.FORBIDDEN, "Administrator access is required for this operation.");
        }
    }
}
