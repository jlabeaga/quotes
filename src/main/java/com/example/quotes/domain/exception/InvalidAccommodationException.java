package com.example.quotes.domain.exception;

public class InvalidAccommodationException extends RuntimeException {

    public InvalidAccommodationException(String message) {
        super(message);
    }
}
