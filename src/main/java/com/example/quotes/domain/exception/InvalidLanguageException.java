package com.example.quotes.domain.exception;

public class InvalidLanguageException extends RuntimeException {

    public InvalidLanguageException(String message) {
        super(message);
    }
}
