package com.example.quotes.adapter.in.rest;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Request body of the quote calculation. It only carries the ids of the catalog products and
 * the dates chosen by the student: prices and product data are retrieved from the catalog.
 * <p>
 * Here only the shape of the request is validated (required fields present); the business
 * rules are validated by the domain.
 */
public record QuoteRequest(
        @NotBlank String email,
        @NotBlank String countryOfResidence,
        @NotNull @Valid ProductPeriod course,
        @Valid ProductPeriod accommodation,
        @Valid ProductPeriod insurance,
        String arrivalTransportId,
        String departureTransportId) {

    /**
     * A catalog product (by id) and the period chosen for it.
     */
    public record ProductPeriod(
            @NotBlank String id,
            @NotNull LocalDate startDate,
            @NotNull LocalDate endDate) {
    }
}
