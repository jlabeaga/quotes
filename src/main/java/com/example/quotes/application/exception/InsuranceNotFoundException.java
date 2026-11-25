package com.example.quotes.application.exception;

import com.example.quotes.domain.valueobject.InsuranceId;

public class InsuranceNotFoundException extends ResourceNotFoundException {

    public InsuranceNotFoundException(InsuranceId id) {
        super("Insurance not found: " + id.getValue());
    }
}
