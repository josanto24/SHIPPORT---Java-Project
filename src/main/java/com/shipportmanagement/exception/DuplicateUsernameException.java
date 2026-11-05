package com.shipportmanagement.exception;

/**
 * Thrown when a registration username is already in use.
 */
public class DuplicateUsernameException extends RuntimeException {

    public DuplicateUsernameException(String message) {
        super(message);
    }
}
