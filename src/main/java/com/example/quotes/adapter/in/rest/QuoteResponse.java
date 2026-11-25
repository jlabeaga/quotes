package com.example.quotes.adapter.in.rest;

import java.math.BigDecimal;

/**
 * Response body of the quote calculation. The subtotal of a service that was not requested is null.
 */
public record QuoteResponse(
        BigDecimal courseSubtotal,
        BigDecimal accommodationSubtotal,
        BigDecimal insuranceSubtotal,
        BigDecimal arrivalTransportSubtotal,
        BigDecimal departureTransportSubtotal,
        BigDecimal total) {
}
