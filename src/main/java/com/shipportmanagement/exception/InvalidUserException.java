package com.shipportmanagement.exception;

/**
 * Thrown when a User has invalid input.
 */
public class InvalidUserException extends Exception {

    public InvalidUserException(String message) {
        super(message);
    }
}
