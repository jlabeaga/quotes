package com.example.quotes.domain.exception;

public class InvalidInsuranceException extends RuntimeException {

    public InvalidInsuranceException(String message) {
        super(message);
    }
}
