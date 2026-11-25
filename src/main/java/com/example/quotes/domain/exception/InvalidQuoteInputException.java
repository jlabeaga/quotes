package com.example.quotes.domain.exception;

public class InvalidQuoteInputException extends RuntimeException {

    public InvalidQuoteInputException(String message) {
        super(message);
    }
}
