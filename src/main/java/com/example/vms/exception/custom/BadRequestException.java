package com.example.vms.exception.custom;

/**
 * Indicates that a request contains invalid or unsupported input.
 */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(message, cause);
    }
}
