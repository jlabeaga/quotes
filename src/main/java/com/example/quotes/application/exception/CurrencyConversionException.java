package com.example.quotes.application.exception;

/**
 * The currency conversion could not be obtained (the converter is down, slow or answered something unusable).
 */
public class CurrencyConversionException extends RuntimeException {

    public CurrencyConversionException(String message, Throwable cause) {
        super(message, cause);
    }

    public CurrencyConversionException(String message) {
        super(message);
    }
}
