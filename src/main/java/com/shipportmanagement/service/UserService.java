package com.shipportmanagement.service;

import com.shipportmanagement.model.User;
import com.shipportmanagement.exception.InvalidUserException;
import com.shipportmanagement.security.BcryptSha256PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Phase 1 Core Java Service: UserService
 * Implements validation and credential verification using Java String handling.
 */
@Service
public class UserService implements UserOperations {
    private final BcryptSha256PasswordEncoder passwordEncoder;

    public UserService(BcryptSha256PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Validates that the provided User object has valid attributes.
     * Demonstrates Core Java String handling (null checks, trimming, empty checks).
     *
     * @param user the user instance to validate
     * @return true if valid
     * @throws InvalidUserException when validation fails
     */
    @Override
    public boolean validateUser(User user) throws InvalidUserException {
        if (user == null) {
            throw new InvalidUserException("User object cannot be null.");
        }
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new InvalidUserException("Username cannot be empty.");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            throw new InvalidUserException("Password cannot be empty.");
        }
        return true;
    }

    /**
     * Authenticates credentials against a given User instance.
     * Demonstrates String comparison and encapsulation.
     *
     * @param user the user entity
     * @param username input username
     * @param password input password
     * @return true if matching
     * @throws InvalidUserException if inputs are invalid
     */
    @Override
    public boolean authenticate(User user, String username, String password) throws InvalidUserException {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new InvalidUserException("Username and password cannot be blank.");
        }
        validateUser(user);
        return user.getUsername().equalsIgnoreCase(username.trim())
                && passwordEncoder.matches(password, user.getPassword());
    }
}
