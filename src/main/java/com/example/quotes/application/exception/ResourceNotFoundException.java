package com.example.quotes.application.exception;

/**
 * Base class of the errors raised when a requested catalog product does not exist.
 * The REST adapter translates it to a 404 response.
 */
public abstract class ResourceNotFoundException extends RuntimeException {

    protected ResourceNotFoundException(String message) {
        super(message);
    }
}
