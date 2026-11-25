package com.example.quotes.domain.exception;

public class InvalidCountryException extends RuntimeException {

    public InvalidCountryException(String message) {
        super(message);
    }
}
