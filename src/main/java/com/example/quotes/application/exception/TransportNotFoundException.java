package com.example.quotes.application.exception;

import com.example.quotes.domain.valueobject.TransportId;

public class TransportNotFoundException extends ResourceNotFoundException {

    public TransportNotFoundException(TransportId id) {
        super("Transport not found: " + id.getValue());
    }
}
