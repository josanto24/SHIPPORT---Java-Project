package com.shipportmanagement.controller;

import com.shipportmanagement.dto.LoginRequest;
import com.shipportmanagement.dto.RegisterRequest;
import com.shipportmanagement.exception.DuplicateUsernameException;
import com.shipportmanagement.exception.InvalidUserException;
import com.shipportmanagement.service.AuthenticationService;
import com.shipportmanagement.service.AuthenticationSessionService;
import com.shipportmanagement.model.User;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * REST controller for authentication endpoints (login, register, session, logout).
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

    @PostMapping("/register")
    public ResponseEntity<Map<String, String>> register(@RequestBody RegisterRequest request) {
        try {
            authenticationService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(Map.of("message", "Registration successful. You can now sign in."));
        } catch (DuplicateUsernameException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", exception.getMessage()));
        } catch (DataIntegrityViolationException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("message", "This username is already registered."));
        } catch (InvalidUserException exception) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", exception.getMessage()));
        } catch (Exception exception) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", "Unable to save registration. Please try again."));
        }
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

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpSession session,
                                                       HttpServletRequest request,
                                                       HttpServletResponse response) {
        sessionService.invalidateSession(session);
        sessionService.clearSessionCookie(request, response);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }
}
