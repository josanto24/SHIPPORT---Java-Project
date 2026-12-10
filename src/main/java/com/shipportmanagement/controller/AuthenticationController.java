package com.shipportmanagement.controller;

import com.shipportmanagement.dto.LoginRequest;
import com.shipportmanagement.exception.InvalidUserException;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.model.User;
import com.shipportmanagement.service.AuthenticationService;
import com.shipportmanagement.service.AuthenticationSessionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller for authentication endpoints (login, session, logout).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final AuthenticationSessionService sessionService;

    public AuthenticationController(AuthenticationService authenticationService,
                                    AuthenticationSessionService sessionService) {
        this.authenticationService = authenticationService;
        this.sessionService = sessionService;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestBody LoginRequest request,
                                                     HttpServletRequest servletRequest) {
        try {
            User user = authenticationService.authenticate(request);
            if (user != null) {
                sessionService.establishSession(servletRequest, user);

                return ResponseEntity.ok(Map.of(
                        "message", "Login successful.",
                        "fullName", user.getDisplayName(),
                        "username", user.getUsername(),
                        "role", user.getRole().name()
                ));
            }

            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Invalid username or password."));
        } catch (InvalidUserException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", exception.getMessage()));
        }
    }

    @GetMapping("/session")
    public ResponseEntity<Map<String, String>> getLoggedInUser(HttpSession session) {
        Map<String, String> user = sessionService.getSessionUser(session);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Please sign in to continue."));
        }
        return ResponseEntity.ok(user);
    }

    @PutMapping("/password")
    public ResponseEntity<Map<String, String>> changePassword(@RequestBody PasswordChangeRequest request,
                                                               HttpSession session) {
        if (session == null || !sessionService.hasValidRole(session)) {
            throw new OperationalApiException(HttpStatus.UNAUTHORIZED, "Please sign in to change your password.");
        }
        String username = (String) session.getAttribute("username");
        authenticationService.changePassword(username, request.currentPassword(), request.newPassword(),
                request.confirmNewPassword());
        return ResponseEntity.ok(Map.of("message", "Password updated successfully."));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpSession session,
                                                       HttpServletRequest request,
                                                       HttpServletResponse response) {
        sessionService.invalidateSession(session);
        sessionService.clearSessionCookie(request, response);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }

    public record PasswordChangeRequest(String currentPassword, String newPassword,
                                        String confirmNewPassword) { }
}
