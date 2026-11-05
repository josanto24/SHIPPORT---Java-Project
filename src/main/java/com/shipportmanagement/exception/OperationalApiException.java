package com.shipportmanagement.exception;

import org.springframework.http.HttpStatus;

public class OperationalApiException extends RuntimeException {
    private final HttpStatus status;

    public OperationalApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
