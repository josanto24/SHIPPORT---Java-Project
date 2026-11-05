package com.shipportmanagement.controller;

import com.shipportmanagement.dto.LoginRequest;
import com.shipportmanagement.dto.RegisterRequest;
import com.shipportmanagement.exception.DuplicateUsernameException;
import com.shipportmanagement.exception.InvalidUserException;
import com.shipportmanagement.model.User;
import com.shipportmanagement.service.AuthenticationService;
import com.shipportmanagement.service.AuthenticationSessionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Form-based Servlet endpoints that share credential and session handling with the JSON API. */
public class AuthenticationServlet extends HttpServlet {

    private final AuthenticationService authenticationService;
    private final AuthenticationSessionService sessionService;

    public AuthenticationServlet(AuthenticationService authenticationService,
                                 AuthenticationSessionService sessionService) {
        this.authenticationService = authenticationService;
        this.sessionService = sessionService;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if ("/logout".equals(path)) {
            sessionService.invalidateSession(request.getSession(false));
            sessionService.clearSessionCookie(request, response);
            response.sendRedirect(request.getContextPath() + "/login.html");
        } else if ("/login".equals(path)) {
            response.sendRedirect(request.getContextPath() + "/login.html");
        } else if ("/register".equals(path)) {
            response.sendRedirect(request.getContextPath() + "/register.html");
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        String path = request.getPathInfo();
        if ("/login".equals(path)) {
            processLogin(request, response);
        } else if ("/register".equals(path)) {
            processRegistration(request, response);
        } else if ("/logout".equals(path)) {
            sessionService.invalidateSession(request.getSession(false));
            sessionService.clearSessionCookie(request, response);
            response.sendRedirect(request.getContextPath() + "/login.html");
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void processLogin(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        LoginRequest credentials = new LoginRequest();
        credentials.setUsername(request.getParameter("username"));
        credentials.setPassword(request.getParameter("password"));
        try {
            User user = authenticationService.authenticate(credentials);
            if (user == null) {
                redirectWithMessage(request, response, "error", "Invalid username or password.");
                return;
            }
            sessionService.establishSession(request, user);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (InvalidUserException exception) {
            redirectWithMessage(request, response, "error", exception.getMessage());
        }
    }

    private void processRegistration(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        RegisterRequest registration = new RegisterRequest();
        registration.setFullName(request.getParameter("fullName"));
        registration.setUsername(request.getParameter("username"));
        registration.setPassword(request.getParameter("password"));
        try {
            authenticationService.register(registration);
            response.sendRedirect(request.getContextPath() + "/login.html?registered=1");
        } catch (DuplicateUsernameException | InvalidUserException exception) {
            redirectWithMessage(request, response, "/register.html", "error", exception.getMessage());
        } catch (RuntimeException exception) {
            redirectWithMessage(request, response, "/register.html", "error",
                    "Unable to complete registration. Please try again.");
        }
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response,
                                     String key, String value) throws IOException {
        redirectWithMessage(request, response, "/login.html", key, value);
    }

    private void redirectWithMessage(HttpServletRequest request, HttpServletResponse response,
                                     String page, String key, String value) throws IOException {
        String encoded = URLEncoder.encode(value, StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + page + "?" + key + "=" + encoded);
    }
}
