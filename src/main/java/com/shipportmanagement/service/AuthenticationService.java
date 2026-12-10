package com.shipportmanagement.service;

import com.shipportmanagement.dto.LoginRequest;
import com.shipportmanagement.dto.RegisterRequest;
import com.shipportmanagement.exception.DuplicateUsernameException;
import com.shipportmanagement.exception.InvalidUserException;
import com.shipportmanagement.exception.OperationalApiException;
import com.shipportmanagement.model.User;
import com.shipportmanagement.model.UserRole;
import com.shipportmanagement.repository.UserRepository;
import com.shipportmanagement.security.BcryptSha256PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Phase 1 Authentication Service
 * Manages user authentication and registration with Core Java String validations.
 */
@Service
public class AuthenticationService {

    private final UserRepository userRepository;
    private final UserOperations userOperations;
    private final BcryptSha256PasswordEncoder passwordEncoder;

    public AuthenticationService(UserRepository userRepository, UserOperations userOperations,
                                 BcryptSha256PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userOperations = userOperations;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user account with String validation.
     */
    public User register(RegisterRequest request) throws InvalidUserException {
        validateRegistration(request);

        String username = request.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateUsernameException("This username is already registered.");
        }

        User user = new User(request.getFullName().trim(), username,
                passwordEncoder.encode(request.getPassword()), UserRole.USER);
        return userRepository.saveAndFlush(user);
    }

    /**
     * Authenticates credentials from the user repository using the configured adaptive password encoder.
     *
     * @param request login credentials DTO
     * @return authenticated User entity, or null if credentials do not match
     * @throws InvalidUserException if username or password are empty/blank
     */
    public User authenticate(LoginRequest request) throws InvalidUserException {
        if (request == null || isBlank(request.getUsername()) || isBlank(request.getPassword())) {
            throw new InvalidUserException("Username and password are required.");
        }

        String username = request.getUsername().trim();
        String password = request.getPassword();
        User user = userRepository.findByUsernameIgnoreCase(username).orElse(null);
        if (user == null) {
            return null;
        }
        return userOperations.authenticate(user, username, password) ? user : null;
    }

    /** Updates only the account named by the authenticated session after verifying its current password. */
    public void changePassword(String username, String currentPassword, String newPassword,
                               String confirmNewPassword) {
        if (username == null || username.isBlank()) {
            throw new OperationalApiException(HttpStatus.UNAUTHORIZED, "Please sign in to change your password.");
        }
        if (currentPassword == null || currentPassword.isBlank()) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Enter your current password.");
        }
        if (newPassword == null || newPassword.isBlank()) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Enter a new password.");
        }
        if (newPassword.length() < 8) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "New password must be at least 8 characters.");
        }
        if (!newPassword.equals(confirmNewPassword)) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "New password and confirmation do not match.");
        }

        User user = userRepository.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new OperationalApiException(HttpStatus.UNAUTHORIZED,
                        "The signed-in account could not be found. Please sign in again."));
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new OperationalApiException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    /**
     * Validates registration fields using Java String checks.
     */
    private void validateRegistration(RegisterRequest request) throws InvalidUserException {
        if (request == null || isBlank(request.getFullName())
                || isBlank(request.getUsername()) || isBlank(request.getPassword())) {
            throw new InvalidUserException("Full name, username, and password are required.");
        }
        if (request.getFullName().trim().length() > 100) {
            throw new InvalidUserException("Full name must be 100 characters or fewer.");
        }
        if (request.getUsername().trim().length() > 50) {
            throw new InvalidUserException("Username must be 50 characters or fewer.");
        }
    }

    /**
     * Helper method to check if a String is null, empty, or whitespace only.
     * Demonstrates Core Java String handling.
     */
    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
