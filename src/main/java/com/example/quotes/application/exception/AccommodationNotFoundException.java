package com.example.quotes.application.exception;

import com.example.quotes.domain.valueobject.AccommodationId;

public class AccommodationNotFoundException extends ResourceNotFoundException {

    public AccommodationNotFoundException(AccommodationId id) {
        super("Accommodation not found: " + id.getValue());
    }
}
