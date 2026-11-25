package com.example.quotes.domain.exception;

public class InvalidTransportException extends RuntimeException {

    public InvalidTransportException(String message) {
        super(message);
    }
}
