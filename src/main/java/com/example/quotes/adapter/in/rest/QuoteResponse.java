package com.example.quotes.adapter.in.rest;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response body of the quote calculation. The subtotal of a service that was not requested is null.
 * The amounts are in {@code currency}, the one of the destination country. {@code converted} has the same
 * amounts in the currency of the country of residence; it is null if both currencies are the same or the
 * conversion was not available.
 */
public record QuoteResponse(
        String currency,
        BigDecimal courseSubtotal,
        BigDecimal accommodationSubtotal,
        BigDecimal insuranceSubtotal,
        BigDecimal arrivalTransportSubtotal,
        BigDecimal departureTransportSubtotal,
        BigDecimal total,
        Converted converted) {

    public record Converted(
            String currency,
            BigDecimal rate,
            LocalDate rateEffectiveDate,
            BigDecimal courseSubtotal,
            BigDecimal accommodationSubtotal,
            BigDecimal insuranceSubtotal,
            BigDecimal arrivalTransportSubtotal,
            BigDecimal departureTransportSubtotal,
            BigDecimal total) {
    }
}
