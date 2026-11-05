package com.shipportmanagement.service;

import com.shipportmanagement.model.User;
import com.shipportmanagement.exception.InvalidUserException;

/**
 * Phase 1 Interface: UserOperations
 * Defines the contract for User validation and authentication.
 */
public interface UserOperations {

    boolean validateUser(User user) throws InvalidUserException;

    boolean authenticate(User user, String username, String password) throws InvalidUserException;
}
